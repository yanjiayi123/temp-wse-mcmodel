import * as monaco from 'monaco-editor';
import { sysMLV2keywords } from '@/views/editor/codeEditor/languages/sysml-v2/keywords'
import { getLibrary, type LibraryDto } from '@/views/menu/api'
import { menuSolve } from '@/views/menu/MenuSolve'
import { type fileInfo, type NamespaceStructure, removeCommentsWithMapping, parseStructure } from '@/views/editor/codeEditor/languages/sysml-v2/checkImportFilePath'
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { toRaw } from 'vue'

interface Root {
  name: string;
  node: NamespaceStructure
}

function wrapInQuotesIfNeeded(name: string): string {
  // 检查是否只包含字母、数字、下划线和通配符
  if (!/^[\w]+$/.test(name)) {
    return `'${name}'`;
  }
  return name;
}

function findInLibrary(pathParts: string[], node: LibraryDto): LibraryDto | null {
  if (!node || typeof node !== 'object' || !('children' in node)) {
    return null;
  }
  if (pathParts.length === 0) return node;

  for (const child of node.children) {
    if (child.name === pathParts[0]) {
      const nextNode = child as LibraryDto;
      return findInLibrary(pathParts.slice(1), nextNode);
    }
  }
  return null;
}

function findInProject(pathParts: string[], roots: Root[]): NamespaceStructure | null {
  let foundRoot = false;
  let currentNode = null;
  for (const root of roots) {
    if (root.name === pathParts[0]) {
      currentNode = root.node;
      foundRoot = true;
      break;
    }
  }
  if (foundRoot) {
    if (pathParts.length > 1) {
      let tmp = currentNode;
      for (const part of pathParts.slice(1)) {
        if (tmp && tmp.children.has(part)) {
          const child = tmp.children.get(part);
          if (child) {
            tmp = child;
          } else {
            return null;
          }
        } else {
          return null;
        }
      }
      return tmp;
    } else {
      return currentNode;
    }
  } else {
    return null;
  }

}

// 判断当前光标是否处于注释区域
export function isInComment(model: monaco.editor.ITextModel, position: monaco.Position): boolean {
  // 获取当前模型的完整内容
  const text = model.getValue();
  // 获取当前模型的语言ID
  const languageId = model.getLanguageId();
  // 对整个文本进行语法分析
  const tokens = monaco.editor.tokenize(text, languageId);

  // 根据Token判断光标是否在注释中
  const lineTokens = tokens[position.lineNumber - 1];
  for (let i = 0; i < lineTokens.length; i++) {
    const token = lineTokens[i];
    const tokenType = token.type;
    const tokenOffset = token.offset;
    if (tokenType.startsWith('comment')) {
      if (lineTokens.length == 1) {
        return true;
      } else if (lineTokens.length > 1) {
        if (i == 0) {
          if (position.column - 1 < lineTokens[i + 1].offset) {
            return true;
          }
        } else if (i == lineTokens.length - 1) {
          if (position.column - 1 >= tokenOffset) {
            return true;
          }
        } else {
          if (position.column - 1 >= tokenOffset && position.column - 1 < lineTokens[i + 1].offset) {
            return true;
          }
        }
      }
    }
  }
  return false; // 光标不在注释中
}

function checkCurrentFile(
    node: NamespaceStructure,
    importPosition: number,
): Root[] {
  console.log(node)
  let currentPath: NamespaceStructure[] = [node];
  let isFatherNode = false;
  let currentNode = node;
  let importObjects: Root[] = [];

  while (!isFatherNode) {
    let found = false;

    for (let [key, tmpNode] of currentNode.children) {
      if (tmpNode.startPos < importPosition && tmpNode.endPos >= importPosition) {
        found = true;
        currentPath.push(tmpNode)
        for (let [childKey, childNode] of currentNode.children) {
          if (childKey !== key) {
            console.log(childKey)
            importObjects.push({name: childKey, node: childNode});
          }
        }
        currentNode = tmpNode;
        break;
      }
    }
    if (!found) {
      isFatherNode = true;
      for (let [childKey, childNode] of currentNode.children) {
        console.log(childKey)
        importObjects.push({name: childKey, node: childNode});
      }
      const fatherNode = currentNode;
    }
  }
  console.log(importObjects);
  return importObjects;
}

// 注册代码补全提供程序
export function registerSysmlCompletionProvider() {
  monaco.languages.registerCompletionItemProvider('sysml', {
    triggerCharacters: [':', ' '], // 触发补全的字符
    provideCompletionItems: async (model, position) => {

      // 排除注释区域的补全
      if (isInComment(model, position)) {
        return { suggestions: [] };
      }

      // 获取整个模型内容
      const fullContent = toRaw(model).getValue();

      // 计算光标在全文中的绝对位置
      const lineCount = model.getLineCount();
      let totalOffset = 0;

      const eol = model.getEOL(); // "\n" 或 "\r\n"
      const eolLength = eol.length;

      // 遍历所有行直到当前行前一行
      for (let i = 1; i < position.lineNumber; i++) {
        const lineContent = model.getLineContent(i);
        totalOffset += lineContent.length + eolLength; // +1 包含换行符
      }

      // 添加当前行光标前的内容
      const currentLineContent = model.getLineContent(position.lineNumber);
      totalOffset += Math.min(position.column - 1, currentLineContent.length);


      const textBeforeCursor = fullContent.substring(0, totalOffset);
      const wordInfo = model.getWordUntilPosition(position);
      const currentLine = model.getLineContent(position.lineNumber);

      if (textBeforeCursor.endsWith(':') && !textBeforeCursor.endsWith('::')) {
        return { suggestions: [] };
      }

      // 匹配 import 语句模式
      const importMatch = textBeforeCursor.match(/import\s+((?:(?:"[^"]*"|'[^']*'|[\w*]+)::)*)((?:"[^"]*|'[^']*|[\w*]*))$/i);
      if (importMatch) {
        const [, existingPath, currentSegment] = importMatch;
        console.log('importMatch', importMatch, existingPath);
        const pathParts = existingPath.split('::')
            .filter(p => p !== '')
            .map(segment => {
              // 去除首尾匹配的引号
              if ((segment.startsWith('"') && segment.endsWith('"')) ||
                  (segment.startsWith("'") && segment.endsWith("'"))) {
                return segment.slice(1, -1);
              }
              return segment;
            });
        console.log(pathParts);
        console.log(importMatch);
        // TODO：考虑是否在前端存储library内容
        const libraryRoot = await getLibrary('sysmlv2'); // 获取库结构
        // 解析结构，建立树型结构structures
        // 搜索父节点，把祖先节点以外的节点加入列表，
        // 把其他文件的一级子节点名加入列表
        // 根据有无还未匹配的路径：若无路径，对所有对象进行匹配；若有路径则按列表顺序一一匹配

        // 构建所有文件的结构树
        const menuStore = menuSolve();
        let allFiles = await menuStore.getAllProjectFiles(); // 获取所有项目文件
        allFiles = allFiles.filter(p => p.path.endsWith('sysml'));
        console.log(allFiles)
        const fileStructures = new Map<string, NamespaceStructure>();
        for (const file of allFiles) {
          const { cleaned: modifiedContent, mapping: mappingPos } = removeCommentsWithMapping(file.content);
          fileStructures.set(file.path, parseStructure(modifiedContent, mappingPos));
        }
        const codeEditorStore = codeEditorSolve();
        const importPosition = importMatch.index;
        const currentFileStructure = fileStructures.get(codeEditorStore.filePath);
        let importObjects = currentFileStructure && importPosition !== undefined ? checkCurrentFile(currentFileStructure, importPosition) : [];
        importObjects.reverse()
        for (const file of allFiles) {
          if (codeEditorStore.filePath !== file.path) {
            const fileStructure = fileStructures.get(file.path);
            if (!fileStructure) continue;
            for (let [nodeName, child] of fileStructure.children) {
              importObjects.push({name: nodeName, node: child})
            }
          }
        }
        let baseSuggestions: any[] = [];
        if (pathParts.length === 0) {
          const projectSugestions = importObjects.map(root => ({
            label: root.name,
            kind: monaco.languages.CompletionItemKind.Module,
            documentation: `路径:${root.name}`,
            insertText: wrapInQuotesIfNeeded(root.name),
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          }));
          const librarySuggestions = libraryRoot.children.map(child => ({
            label: child.name,
            kind: monaco.languages.CompletionItemKind.Module,
            documentation: `路径:${child.name}`,
            insertText: wrapInQuotesIfNeeded(child.name),
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          }));
          baseSuggestions = [...projectSugestions, ...librarySuggestions];
        } else if (pathParts.length !== 0) {
          console.log(pathParts.join(''));
          console.log(importObjects);
          console.log(importMatch);
          let target = findInProject(pathParts, importObjects);
          if (target) {
            baseSuggestions = Array.from(target.children).map(([name, child]) => ({
              label: name, // 使用 Map 的键作为 name
              kind: monaco.languages.CompletionItemKind.Module,
              documentation: `路径:${name}`,
              insertText: wrapInQuotesIfNeeded(name),
              range: {
                startLineNumber: position.lineNumber,
                endLineNumber: position.lineNumber,
                startColumn: wordInfo.startColumn,
                endColumn: wordInfo.endColumn
              }
            }));
          } else {
            let targetNode = findInLibrary(pathParts, libraryRoot);
            if (targetNode && targetNode.children) {
              // 创建基础建议数组
              baseSuggestions = targetNode.children.map(child => ({
                label: child.name,
                kind: monaco.languages.CompletionItemKind.Module,
                documentation: `路径:${child.name}`,
                insertText: wrapInQuotesIfNeeded(child.name),
                range: {
                  startLineNumber: position.lineNumber,
                  endLineNumber: position.lineNumber,
                  startColumn: wordInfo.startColumn,
                  endColumn: wordInfo.endColumn
                }
              }));
            } else {
              return { suggestions : []};
            }
          }
        }
        // 添加特殊通配符建议项
        const wildcardSuggestions = [
          {
            label: '*',
            kind: monaco.languages.CompletionItemKind.Operator,
            documentation: '通配符匹配任意单级元素',
            insertText: '*',
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          },
          {
            label: '**',
            kind: monaco.languages.CompletionItemKind.Operator,
            documentation: '递归通配符匹配多级元素',
            insertText: '**',
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          }
        ];
        return {
          suggestions: [...wildcardSuggestions, ...baseSuggestions]
        };
      }

      // 生成去重后的建议项
      const suggestions: monaco.languages.CompletionItem[] = Array.from(new Set(sysMLV2keywords))
          .map(keyword => ({
            label: keyword,
            kind: monaco.languages.CompletionItemKind.Keyword,
            documentation: `SysML 关键字: ${keyword}`,
            insertText: keyword,
            range: {
              startLineNumber: position.lineNumber,
              endLineNumber: position.lineNumber,
              startColumn: wordInfo.startColumn,
              endColumn: wordInfo.endColumn
            }
          }));

      const contextSuggestion = {
        label: 'attributes',
        kind: monaco.languages.CompletionItemKind.Snippet,
        insertText: 'attributes {\n\t$0\n}',
        insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
        detail: '块属性定义模板',
        documentation: '插入属性定义代码块',
        range: {
          startLineNumber: position.lineNumber,
          endLineNumber: position.lineNumber,
          startColumn: wordInfo.startColumn,
          endColumn: wordInfo.endColumn
        }
      };

      if (/block\s+\w+\s*\{?$/.test(currentLine) && !suggestions.some(s => s.label === 'attributes')) {
        suggestions.push(contextSuggestion);
      }

      return { suggestions };
    }
  });
}