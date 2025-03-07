import * as monaco from 'monaco-editor';
import { menuSolve } from '@/views/menu/MenuSolve';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { outputSolve } from '@/views/output/OutputSolve';
import { toRaw } from 'vue'

interface fileInfo {
    path: string; // 文件路径
    content: string; // 文件内容
}

type SysMLType =
    'package' | 'block' | 'item' | 'part' | 'interface' | 'enum' | 'actor' |
    'valueType' | 'port' | 'connector' | 'constraint' | 'analysis' | 'event' |
    'state' | 'transition' | 'view' | 'viewpoint' | 'requirement' | 'case' |
    'objective' | 'metadata' | 'render' | 'exhibit' | 'attribute' | 'action' |
    'occurrence' | 'flow' | 'message' | 'verify' | 'variant' | null;

// 注册SysML导入路径验证诊断程序
export function registerImportValidator() {
    // 立即处理现有模型
    const handleExistingModels = () => {
        monaco.editor.getModels().forEach(model => {
            if (model.getLanguageId() === 'sysml') {
                setupModelValidation(model);
            }
        });
    };

    // 提取模型验证
    const setupModelValidation = (model: monaco.editor.ITextModel) => {
        // 创建防抖验证函数
        const debouncedUpdate = debounce(async () => {
            if (model.isDisposed()) return;
            try {
                const markers = await validateImports(model);
                monaco.editor.setModelMarkers(model, 'sysml-import', markers);
            } catch (error) {
                console.error('Validation error:', error);
            }
        }, 300);

        // 获取存储实例
        const codeEditorStore = codeEditorSolve();

        // 创建明确的取消函数
        const cancelFn = () => {
            debouncedUpdate.cancel();       // 取消待处理的验证
            model.onDidChangeContent(()=>{}); // 强制清理监听器
        };

        // 注册取消函数到全局集合
        codeEditorStore.pendingValidations.add(cancelFn);

        // 初始化立即验证
        debouncedUpdate();

        // 监听内容变化
        const disposable = model.onDidChangeContent(debouncedUpdate);

        // 模型销毁时清理
        model.onWillDispose(() => {
            // 移除监听器
            disposable.dispose();

            // 清除验证标记
            monaco.editor.setModelMarkers(model, 'sysml-import', []);

            // 从待清理集合移除
            codeEditorStore.pendingValidations.delete(cancelFn);

            // 立即执行取消操作
            cancelFn();
        });
    };

    // 统一验证
    const validateImports = async (model: monaco.editor.ITextModel) => {
        if (model.isDisposed()) {
            console.warn('Model already disposed, skip validation');
            return [];
        }
        const markers: monaco.editor.IMarkerData[] = [];
        const outputStore = outputSolve();
        const codeEditorStore = codeEditorSolve();

        try {
            const currentFile = {
                path: codeEditorStore.getFilePath(),
                content: codeEditorStore.getFileContent()
            };
            const menuStore = menuSolve();
            const allFiles = await menuStore.getAllProjectFiles(); // 获取所有项目文件

            // 构建所有文件的结构树
            const fileStructures = new Map<string, NamespaceStructure>();
            for (const file of [currentFile, ...allFiles]) {
                fileStructures.set(file.path, parseStructure(file.content));
                //console.log(fileStructures)
            }

            const content = toRaw(model).getValue();

            // 匹配SysML v2导入语句（支持通配符和别名）
            const importRegex = /import\s+((?:['"][^'"]*['"]|[\w*]+)(?:::((?:['"][^'"]*['"]|[\w*]+)))*)\s*(?:as\s+\w+)?\s*;/g;
            let match;

            while ((match = importRegex.exec(content))) {
                console.log(match[0])
                const fullImport = match[0];
                const importPath = match[1];

                // 解析路径部分（支持带引号的每个段）
                const pathParts = parseImportPath(importPath);

                // 计算错误位置（需要更精确的位置计算）
                const pathStart = match.index + fullImport.indexOf(importPath);
                const pathEnd = pathStart + importPath.length;

                const foundIn = [
                    currentFile.path,
                    ...allFiles.filter(f => !f.path.startsWith('/sysml-stdlib/')).map(f => f.path),
                    ...allFiles.filter(f => f.path.startsWith('/sysml-stdlib/')).map(f => f.path)
                ].find(filePath =>
                    checkPathInStructure(fileStructures.get(filePath)!, pathParts)
                );

                if (!foundIn) {
                    const startPos = model.getPositionAt(pathStart);
                    const endPos = model.getPositionAt(pathEnd);
                    markers.push({
                        message: `Couldn't resolve reference to Membership ${importPath}`,
                        severity: monaco.MarkerSeverity.Error,
                        startLineNumber: startPos.lineNumber,
                        startColumn: startPos.column,
                        endLineNumber: endPos.lineNumber,
                        endColumn: endPos.column
                    });
                }
            }
        } catch (error) {
            console.error('路径验证失败:', error);
        } finally {
            // 将验证结果同步到输出面板
            outputStore.setProblems(markers.map(marker => ({
                severity: convertSeverity(marker.severity),
                message: marker.message,
                line: marker.startLineNumber,
                column: marker.startColumn
            })));
        }
        return markers;
    };

    // 注册全局监听
    handleExistingModels();

    monaco.editor.onDidCreateModel(model => {
        if (model.getLanguageId() === 'sysml') {
            setupModelValidation(model);
        }
    });

    monaco.languages.registerDocumentSemanticTokensProvider('sysml', {
        getLegend: () => ({
            tokenTypes: ['invalidImport'],
            tokenModifiers: []
        }),
        provideDocumentSemanticTokens: async (model) => {
            const markers = await validateImports(model);
            const tokens = markers.flatMap(marker => [
                marker.startLineNumber,
                marker.startColumn - 1,
                marker.endColumn - marker.startColumn,
                0, // tokenTypeIndex
                0  // tokenModifiers
            ]);

            return { data: new Uint32Array(tokens) };
        },
        releaseDocumentSemanticTokens: () => {}
    });
}

// 命名空间结构表示
interface NamespaceStructure {
    children: Map<string, NamespaceStructure>;
    type: SysMLType; // 元素类型
}

function parseImportPath(importPath: string): string[] {
    const parts: string[] = [];
    let current = '';
    let inQuote = false;
    let quoteChar = '';
    let escape = false;

    for (let i = 0; i < importPath.length; i++) {
        const char = importPath[i];

        if (escape) {
            current += char;
            escape = false;
            continue;
        }

        if (char === '\\') {
            escape = true;
            continue;
        }

        if (inQuote) {
            if (char === quoteChar) {
                inQuote = false;
                parts.push(current);
                current = '';
                i++; // 跳过接下来的::分隔符
                continue;
            }
            current += char;
        } else {
            if (char === '"' || char === "'") {
                inQuote = true;
                quoteChar = char;
                continue;
            }

            if (char === ':' && importPath[i+1] === ':') {
                parts.push(current.trim());
                current = '';
                i++; // 跳过第二个:
                continue;
            }

            current += char;
        }
    }

    if (current) parts.push(current.trim());
    return parts.filter(p => p.length > 0);
}

// 解析文件结构
function parseStructure(content: string): NamespaceStructure {
    const root: NamespaceStructure = { children: new Map(), type: null };
    const stack: NamespaceStructure[] = [root];

    // 匹配嵌套结构
    const combinedRegex = /({)|(})|(?<!\w)(?<type>package|block|item|part|interface|enum|actor|valueType|port|connector|constraint|analysis|event|state|transition|view|viewpoint|requirement|case|objective|metadata|render|exhibit|attribute|action|occurrence|flow|message|verify|variant)\b\s*(?:def\s+)?(?:(?<quote>["'])(?<nameQuoted>(?:\\\k<quote>|.)*?)\k<quote>|(?<name>[\w-]+))(?:[^;{]*?)(?<terminator>[;{])/g;
    let match;

    while ((match = combinedRegex.exec(content)) !== null) {
        // 处理结构闭合
        if (match[1]) { // 匹配到 {
            continue; // 已经在元素处理中处理过
        } else if (match[2]) { // 匹配到 }
            if (stack.length > 1) stack.pop();
            continue;
        }

        // 处理元素定义
        const type = match.groups?.type as SysMLType;
        const rawName = match.groups?.nameQuoted || match.groups?.name;
        const terminator = match.groups?.terminator;

        if (!type || !rawName) continue;

        // 处理转义字符
        const name = rawName
            .replace(/\\"/g, '"')
            .replace(/\\'/g, "'");

        const current = stack[stack.length - 1];
        const newNode: NamespaceStructure = {
            children: new Map(),
            type: type
        };
        current.children.set(name, newNode);

        // 处理结构开始
        if (terminator === '{') {
            stack.push(newNode);
        }
    }

    return root;
}

// 检查路径是否存在结构树中
function checkPathInStructure(
    structure: NamespaceStructure,
    pathParts: string[]
): boolean {
    let current = structure;

    for (const part of pathParts) {

        if (!current.children.has(part)) {
            console.groupEnd();
            return false;
        }
        current = current.children.get(part)!;
    }
    return true;
}

// 检查文件内容是否包含对象定义
function checkObjectExists(content: string, objectName: string): boolean {
    // 匹配SysML v2元素定义（包含命名空间）
    const regex = /(package|block|enum|interface|part|port|connector|constraint|item|actor|valueType)\s+((?:[\w]+::)*[\w]+)/g;
    let match;
    while ((match = regex.exec(content)) !== null) {
        console.log(match[2]);
        const fullName = match[2];
        const baseName = fullName.split('::').pop()!;
        console.log(baseName);
        if (baseName === objectName) return true;
    }
    return false;
}

// 严重级别转换函数
function convertSeverity(severity: monaco.MarkerSeverity): string {
    switch (severity) {
        case monaco.MarkerSeverity.Error: return 'error';
        case monaco.MarkerSeverity.Warning: return 'warning';
        case monaco.MarkerSeverity.Info: return 'info';
        default: return 'error';
    }
}

const debounce = (fn: Function, delay: number) => {
    let timer: number;
    const wrappedFn = (...args: any[]) => {
        clearTimeout(timer);
        timer = setTimeout(() => fn(...args), delay);
    };
    wrappedFn.cancel = () => clearTimeout(timer); // 暴露取消方法
    return wrappedFn;
};
