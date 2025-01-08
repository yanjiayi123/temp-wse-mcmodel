import type { FileSystemStore } from '../stores/fileSystem'
import { useEditorStore } from '../stores/editor'

type EditorStore = ReturnType<typeof useEditorStore>

interface TreeNode {
  name: string;
  type: 'directory' | 'structure' | 'file' | string;
  children: TreeNode[];
  filePath?: string;
  parent?: TreeNode;
}

// 从目录获取所有文件
export const getAllFilesFromDirectory = async (
  dirHandle: FileSystemDirectoryHandle,
  path: string = ''
): Promise<File[]> => {
  const files: File[] = []
  for await (const entry of dirHandle.values()) {
    const newPath = path ? `${path}/${entry.name}` : entry.name
    if (entry.kind === 'file') {
      const file = await entry.getFile()
      const newFile = new File([file], newPath, { type: file.type })
      Object.defineProperty(newFile, 'webkitRelativePath', {
        value: newPath
      })
      files.push(newFile)
    } else if (entry.kind === 'directory') {
      const subFiles = await getAllFilesFromDirectory(entry, newPath)
      files.push(...subFiles)
    }
  }
  return files
}

// 获取文件句柄
export const getFileHandle = async (
  dirHandle: FileSystemDirectoryHandle, 
  filePath: string
): Promise<FileSystemFileHandle> => {
  const parts = filePath.split('/')
  let currentHandle: FileSystemDirectoryHandle = dirHandle
  
  for (let i = 0; i < parts.length - 1; i++) {
    const part = parts[i]
    if (!part) continue
    try {
      currentHandle = await currentHandle.getDirectoryHandle(part, { create: true })
    } catch (error) {
      throw error
    }
  }

  const fileName = parts[parts.length - 1]
  try {
    const fileHandle = await currentHandle.getFileHandle(fileName, { create: true })
    return fileHandle
  } catch (error) {
    throw error
  }
}

// 构建文件树
export function buildFileTree(files: any[]): TreeNode {
  const root: TreeNode = {
    name: 'root',
    type: 'directory',
    children: [],
    filePath: ''
  };

  files.forEach(file => {
    let current = root;
    const parts = file.path.split('/');
    
    parts.forEach((part, index) => {
      if (index === parts.length - 1) {
        const newNode = {
          name: part,
          type: 'file',
          filePath: file.path,
          content: file.content,
          parent: current
        };
        current.children = current.children || [];
        current.children.push(newNode);
      } else {
        let child = current.children?.find(c => c.name === part);
        if (!child) {
          child = {
            name: part,
            type: 'directory',
            children: [],
            parent: current
          };
          current.children = current.children || [];
          current.children.push(child);
        }
        current = child;
      }
    });
  });

  return root;
}

// 处理文件和句柄的基础操作
export const handleFiles = async (
  files: File[],
  handle: FileSystemDirectoryHandle | FileSystemFileHandle,
  fileSystemStore: FileSystemStore,
  editorStore: EditorStore,
  clearTreeState: () => void
) => {
  // 清理状态
  clearTreeState()
  fileSystemStore.clearFiles()
  editorStore.setContent('')
  editorStore.setFilePath('')
  editorStore.setStructurePath('')
  editorStore.setErrorMessage('')

  // 文件大小限制检查
  const MAX_FILE_SIZE = 100 * 1024 * 1024
  let totalSize = 0
  for (const file of files) {
    totalSize += file.size
    if (totalSize > MAX_FILE_SIZE) {
      throw new Error(`上传文件总大小不能超过100MB，当前大小：${(totalSize / (1024 * 1024)).toFixed(2)}MB`)
    }
  }

  const rootFolderName = handle.name
  console.log('rootFolderName', rootFolderName)
  // 读取并保存文件
  const formData = new FormData()
  formData.append('root', rootFolderName)
  for (const file of files) {
    const content = await file.text()
    const filePath = file.webkitRelativePath || file.name
    fileSystemStore.saveFile(filePath, content)
    
    if (handle.kind === 'directory') {
      const fileHandle = await getFileHandle(handle as FileSystemDirectoryHandle, filePath)
      fileSystemStore.saveFileHandle(filePath, fileHandle)
    } else {
      fileSystemStore.saveFileHandle(filePath, handle as FileSystemFileHandle)
    }
    console.log('files', file)
    formData.append('files', file)
  }

  return formData
}