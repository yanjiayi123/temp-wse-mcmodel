import * as monaco from 'monaco-editor';

// 添加 SysML 格式化提供程序
export function registerKermlFormattingProvider() {
    monaco.languages.registerDocumentFormattingEditProvider('kerml', {
        provideDocumentFormattingEdits(model) {
            const text = model.getValue()
            const lines = text.split(/\r?\n/)
            const formatted = []
            let indentLevel = 0

            for (let line of lines) {
                let trimmedLine = line.trim()
                trimmedLine = trimmedLine
                    .replace(/\s+([{}()\[\];])/g, '$1')
                    .replace(/([{}()\[\]])\s+/g, '$1')
                    .replace(/\s+/g, ' ')
                    .trim()

                if (trimmedLine.match(/^[}\])]/) && indentLevel > 0) {
                    indentLevel--
                }

                if (trimmedLine.length > 0) {
                    formatted.push('    '.repeat(indentLevel) + trimmedLine)
                } else {
                    formatted.push('')
                }

                if (trimmedLine.match(/[{\[(]$/)) {
                    indentLevel++
                }
            }

            return [{
                range: model.getFullModelRange(),
                text: formatted.join('\n')
            }]
        }
    })
}