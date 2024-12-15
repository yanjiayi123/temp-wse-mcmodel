import * as monaco from 'monaco-editor'
import { sysMLV2defKeywords, sysMLV2Lib } from '../config'
import type { FileSystemStore } from '../stores/fileSystem'

// 查找匹配的右括号位置
export function findMatchingBracket(content: string, openPos: number): number {
    let level = 1
    let pos = openPos + 1
    
    while (pos < content.length && level > 0) {
      if (content[pos] === '{') {
        level++
      } else if (content[pos] === '}') {
        level--
      }
      pos++
    }
    return pos - 1
}

// 在指定范围内搜索后续元素
export function searchInRange(content: string, start: number, end: number, _remainingElements: string[], parentPath: string = ''): string[] {
    const paths: string[] = []
    let currentLevel = 0
    let currentPosition = start
    
    const defKeywords = sysMLV2defKeywords
    const defKeywordsPattern = defKeywords.join('|')
    const elementPattern = new RegExp(`^(?:\\b(?:${defKeywordsPattern})\\s+)+([a-zA-Z0-9_]+)(?:\\s*[={]|\\s*$|\\s*;|\\s+)`)
    
    while (currentPosition < end) {
        while (currentPosition < end && /\s/.test(content[currentPosition])) {
            currentPosition++
        }
        
        if (content[currentPosition] === '{') {
            currentLevel++
            currentPosition++
        } else if (content[currentPosition] === '}') {
            currentLevel--
            currentPosition++
            if (currentLevel < 0) break
        } else if (currentLevel === 0) {
            const restContent = content.slice(currentPosition, end)
            const match = restContent.match(elementPattern)
            // 确保搜索的是’元素‘
            if (match) {
                const elementName = match[1]
                const elementPath = parentPath ? `${parentPath}::${elementName}` : elementName
                
                // 查找下一个左括号位置
                const searchStart = currentPosition
                let bracketPos = -1
                let tempPos = searchStart
                
                // 跳过所有空白字符和换行符，直到找到左括号或分号
                while (tempPos < end) {
                    // 跳过空白字符和换行符
                    while (tempPos < end && (/\s/.test(content[tempPos]) || content[tempPos] === '\n')) {
                        tempPos++
                    }
                    
                    if (content[tempPos] === '{') {
                        bracketPos = tempPos
                        // 打印左括号到结束位置的内容
                        // const endPos = findMatchingBracket(content, tempPos)
                        // console.log('找到左括号，内容:', content.slice(tempPos, endPos + 1))
                        break
                    } else if (content[tempPos] === ';') {
                        break
                    }
                    // 如果不是左括号也不是分号，继续向前搜索
                    tempPos++
                }
                // console.log('currentElementPath:', elementPath)
                // console.log('bracketPos:', bracketPos)
                if (bracketPos !== -1 && bracketPos < end) {
                    // console.log('找到左括号，这是一个块级元素')
                    // 如果有左括号，这是一个块级元素
                    const endPos = findMatchingBracket(content, bracketPos)
                    // 先添加当前块级元素的路径
                    paths.push(elementPath)
                    // 递归搜索子元素，传递当前元素路径作为父路径
                    const subPaths = searchInRange(content, bracketPos + 1, endPos, [], elementPath)
                    paths.push(...subPaths)
                    currentPosition = endPos + 1
                } else {
                    // console.log('没有找到左括号，这是一个叶子节点')
                    // 如果没有左括号，这是一个叶子节点
                    paths.push(elementPath)
                    currentPosition += match[0].length
                }
            } else {
                currentPosition++
            }
        } else {
            currentPosition++
        }
    }
    
    return paths
}

// 递归查找嵌套范围
export function findNestedRanges(content: string, start: number, end: number, elements: string[]): Array<{start: number, end: number}> {
    const ranges: Array<{start: number, end: number}> = []
    let currentPosition = start
    let currentLevel = 0
    
    while (currentPosition < end) {
      if (content[currentPosition] === '{') {
        currentLevel++
        if (currentLevel === 1) {
          const beforeBracket = content.slice(start, currentPosition)
          if (beforeBracket.includes(elements[0])) {
            const nextStartPos = currentPosition + 1
            const nextEndPos = findMatchingBracket(content, currentPosition)

            if (elements.length === 1) {
              ranges.push({
                start: nextStartPos,
                end: nextEndPos
              })
            } else {
              // 继续递归查找下一级元素
              const nextRanges = findNestedRanges(
                content,
                nextStartPos,
                nextEndPos,
                elements.slice(1)
              )
              ranges.push(...nextRanges)
            }
            currentPosition = nextEndPos + 1
            continue
          }
        }
      } else if (content[currentPosition] === '}') {
        currentLevel--
      }
      currentPosition++
    }
    return ranges
}

// 搜索导入元素
export function searchImportElements(elements: string[], files: Map<string, {content: string}>): string[] {
    // 先搜索库文件
    const librarySuggestions = searchLibraryElements(elements)
  
    console.log('开始搜索导入元素:', elements);
    const suggestions: string[] = []
    
    // 创建定义关键字模式
    const defKeywords = sysMLV2defKeywords
    const defKeywordsPattern = defKeywords.join('|')
    const elementDefPattern = new RegExp(`\\b(?:${defKeywordsPattern})\\s+${elements[0]}\\b`)
    
    for (const [filePath, fileData] of files) {
        const content = fileData.content.replace(/\r?\n/g, ' ')
        let currentLevel = 0
        let currentPosition = 0
        let lockedRanges: Array<{start: number, end: number}> = []
        
        while (currentPosition < content.length) {
            if (content[currentPosition] === '{') {
                currentLevel++
                // 检查前面的内容是否包含带有定义关键字的目标元素
                const beforeBracket = content.slice(0, currentPosition)
                if (currentLevel === 1 && elementDefPattern.test(beforeBracket)) {
                    const startPos = currentPosition + 1
                    const endPos = findMatchingBracket(content, currentPosition)
                    
                    if (elements.length > 1) {
                        const nextRanges = findNestedRanges(
                            content,
                            startPos,
                            endPos,
                            elements.slice(1)
                        )
                        lockedRanges.push(...nextRanges)
                    } else {
                        lockedRanges.push({
                            start: startPos,
                            end: endPos
                        })
                    }
                    
                    if (lockedRanges.length > 0) {
                        for (const range of lockedRanges) {
                            const paths = searchInRange(content, range.start, range.end, [])
                            suggestions.push(...paths)
                        }
                        return [...new Set(suggestions)]
                    }
                    
                    currentPosition = endPos + 1
                    continue
                }
            } else if (content[currentPosition] === '}') {
                currentLevel--
            }
            currentPosition++
        }
    }
    return [...new Set([...librarySuggestions, ...suggestions])]
}

// 搜索库文件中的元素
export function searchLibraryElements(elements: string[]): string[] {
  const suggestions: string[] = []
  const content = sysMLV2Lib.replace(/\r?\n/g, ' ')
  let currentLevel = 0
  let currentPosition = 0
  let lockedRanges: Array<{start: number, end: number}> = []
  
  while (currentPosition < content.length) {
      if (content[currentPosition] === '{') {
          currentLevel++
          if (currentLevel === 1 && content.slice(0, currentPosition).includes(elements[0])) {
              const startPos = currentPosition + 1
              const endPos = findMatchingBracket(content, currentPosition)
              
              if (elements.length > 1) {
                  const nextRanges = findNestedRanges(
                      content,
                      startPos,
                      endPos,
                      elements.slice(1)
                  )
                  lockedRanges.push(...nextRanges)
              } else {
                  lockedRanges.push({
                      start: startPos,
                      end: endPos
                  })
              }
              
              if (lockedRanges.length > 0) {
                  for (const range of lockedRanges) {
                      const paths = searchInRange(content, range.start, range.end, [])
                      suggestions.push(...paths)
                  }
              }
              
              currentPosition = endPos + 1
              continue
          }
      } else if (content[currentPosition] === '}') {
          currentLevel--
      }
      currentPosition++
  }
  
  return [...new Set(suggestions)]
}

export function createCompletionProvider(fileSystemStore: FileSystemStore) {
  return monaco.languages.registerCompletionItemProvider('*', {
      triggerCharacters: [':'],
      provideCompletionItems: (model, position) => {
          const lineContent = model.getLineContent(position.lineNumber)
          const wordUntilPosition = model.getWordUntilPosition(position)
          
          const beforeCursor = lineContent.substring(0, position.column - 1)
          const importMatch = beforeCursor.match(/import\s+([^]+)/i)
          
          if (importMatch) {
              const fullPath = importMatch[1].trim()
              const elements = fullPath.split('::').filter(e => e.length > 0)
              const suggestions = searchImportElements(elements, fileSystemStore.fileContents)
              
              return {
                  suggestions: suggestions.map(path => ({
                      label: path,
                      kind: monaco.languages.CompletionItemKind.Reference,
                      detail: '导入路径',
                      insertText: path,
                      range: {
                          startLineNumber: position.lineNumber,
                          endLineNumber: position.lineNumber,
                          startColumn: wordUntilPosition.startColumn,
                          endColumn: wordUntilPosition.endColumn
                      }
                  }))
              }
          }
          return { suggestions: [] }
      }
  })
}
