import { TreeNode } from './TreeSolve';

interface ProjectData {
  name: string;
  root: TreeNode;
  fileSystem: Map<string, { content: string }>;
  images: Map<string, string>;
  timestamp: number;
}

interface SerializedProjectData {
  name: string;
  root: TreeNode;
  fileSystem: [string, { content: string }][];
  images: [string, string][];
  timestamp: number;
}

class StorageManager {
  private dbName = 'projectStorage';
  private dbVersion = 1;
  private db: IDBDatabase | null = null;

  private serializeTreeNode(node: TreeNode): any {
    console.log("序列化节点路径：", node.filePath)
    return {
      name: node.name,
      type: node.type,
      filePath: node.filePath,
      children: node.children ? node.children.map(child => this.serializeTreeNode(child)) : undefined,
      parent: undefined
    };
  }

  private deserializeTreeNode(node: any, parent?: TreeNode): TreeNode {
    const treeNode: TreeNode = {
      name: node.name,
      type: node.type,
      filePath: node.filePath,
      parent: parent
    };
    
    if (node.children) {
      treeNode.children = node.children.map((child: any) => 
        this.deserializeTreeNode(child, treeNode)
      );
    }
    
    return treeNode;
  }

  private serializeProjectData(data: ProjectData): SerializedProjectData {
    console.log('Serializing project data:', data);
    
    // 深度序列化 fileSystem，移除 Proxy 和特殊对象
    const serializedFileSystem = Array.from(data.fileSystem.entries()).map(([key, value]) => {
      return [
        key,
        {
          content: value.content,
          filePath: value.filePath || key,
          lastModified: value.lastModified || Date.now()
        }
      ];
    });

    // 序列化 images
    const serializedImages = Array.from(data.images.entries()).map(([key, value]) => [key, value]);

    const serialized = {
      name: data.name,
      root: this.serializeTreeNode(data.root),
      fileSystem: serializedFileSystem,
      images: serializedImages,
      timestamp: data.timestamp
    };
    
    console.log('Serialized result:', JSON.parse(JSON.stringify(serialized)));
    return serialized;
  }

  private deserializeProjectData(data: SerializedProjectData): ProjectData {
    return {
      name: data.name,
      root: this.deserializeTreeNode(data.root),
      fileSystem: new Map(data.fileSystem),
      images: new Map(data.images),
      timestamp: data.timestamp
    };
  }

  async initDB(): Promise<void> {
    return new Promise((resolve, reject) => {
      const request = indexedDB.open(this.dbName, this.dbVersion);

      request.onerror = () => reject(request.error);
      request.onsuccess = () => {
        this.db = request.result;
        resolve();
      };

      request.onupgradeneeded = (event) => {
        const db = (event.target as IDBOpenDBRequest).result;
        if (!db.objectStoreNames.contains('projects')) {
          db.createObjectStore('projects', { keyPath: 'name' });
        }
      };
    });
  }

  async saveProject(projectData: ProjectData): Promise<void> {
    if (!this.db) await this.initDB();

    return new Promise((resolve, reject) => {
      const transaction = this.db!.transaction(['projects'], 'readwrite');
      const store = transaction.objectStore('projects');

      const getAllRequest = store.getAll();

      getAllRequest.onsuccess = () => {
        console.log('Current stored projects:', getAllRequest.result);
        const projects = getAllRequest.result.map(p => {
          console.log('Deserializing stored project:', p);
          return this.deserializeProjectData(p);
        });
        
        // 移除同名项目
        const filteredProjects = projects.filter(p => p.name !== projectData.name);
        // 添加新项目
        filteredProjects.push(projectData);
        // 按时间戳排序
        filteredProjects.sort((a, b) => b.timestamp - a.timestamp);
        
        // 只保留最新的三个项目
        const projectsToKeep = filteredProjects.slice(0, 3);
        console.log('Projects to keep:', projectsToKeep);
        
        const serializedProjects = projectsToKeep.map(p => {
          console.log('Serializing project:', p);
          return this.serializeProjectData(p);
        });
        console.log('Final serialized projects:', serializedProjects);

        const clearRequest = store.clear();
        
        clearRequest.onsuccess = () => {
          serializedProjects.forEach((project, index) => {
            console.log(`Adding project ${index}:`, project);
            store.add(project);
          });
        };

        transaction.oncomplete = () => resolve();
        transaction.onerror = (event) => {
          console.error('Transaction error:', event);
          reject(transaction.error);
        };
      };

      getAllRequest.onerror = (event) => {
        console.error('GetAll error:', event);
        reject(getAllRequest.error);
      };
    });
  }

  async getProject(name: string): Promise<ProjectData | null> {
    if (!this.db) await this.initDB();

    return new Promise((resolve, reject) => {
      const transaction = this.db!.transaction(['projects'], 'readonly');
      const store = transaction.objectStore('projects');
      const request = store.get(name);

      request.onsuccess = () => {
        const result = request.result;
        resolve(result ? this.deserializeProjectData(result) : null);
      };
      request.onerror = () => reject(request.error);
    });
  }

  async getAllProjects(): Promise<ProjectData[]> {
    if (!this.db) await this.initDB();

    return new Promise((resolve, reject) => {
      const transaction = this.db!.transaction(['projects'], 'readonly');
      const store = transaction.objectStore('projects');
      const request = store.getAll();

      request.onsuccess = () => {
        resolve(request.result.map(p => this.deserializeProjectData(p)));
      };
      request.onerror = () => reject(request.error);
    });
  }

  private async clearAllProjects(): Promise<void> {
    if (!this.db) await this.initDB();

    return new Promise((resolve, reject) => {
      const transaction = this.db!.transaction(['projects'], 'readwrite');
      const store = transaction.objectStore('projects');
      const request = store.clear();

      request.onsuccess = () => resolve();
      request.onerror = () => reject(request.error);
    });
  }
}

export const storageManager = new StorageManager(); 