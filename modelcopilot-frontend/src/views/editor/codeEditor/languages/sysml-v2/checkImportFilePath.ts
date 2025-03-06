import * as monaco from 'monaco-editor';
import { menuSolve } from '@/views/menu/MenuSolve';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { outputSolve } from '@/views/output/OutputSolve';
import { toRaw } from 'vue'

interface fileInfo {
    path: string; // 文件路径
    content: string; // 文件内容
}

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
            const otherFiles = await menuStore.findImportedFiles(currentFile.path);
            const currentFilePath = currentFile.path;
            //const otherFilesPath = otherFiles.map(file => file.path);
            const content = toRaw(model).getValue();

            // 匹配所有导入语句
            const importRegex = /import\s+([\w<>]+?)\s+from\s+['"](.*?)['"]/g;
            let match;

            while ((match = importRegex.exec(content))) {
                const importName = match[1];
                const importPath = match[2];
                const importStr = match[0];

                // 计算对象名在内容中的位置
                const importKeywordLen = 'import '.length;
                const fromIndexInImportStr = importStr.indexOf(' from ');
                if (fromIndexInImportStr === -1) continue;

                const namePart = importStr.substring(importKeywordLen, fromIndexInImportStr).trim();
                const nameStartInMatch = importKeywordLen;
                const nameEndInMatch = nameStartInMatch + namePart.length;

                const nameStartOffset = match.index + nameStartInMatch;
                const nameEndOffset = match.index + nameEndInMatch;

                // 计算路径在内容中的位置
                const pathStartInMatch = importStr.indexOf(importPath);
                const pathStartOffset = match.index + pathStartInMatch;
                const pathEndOffset = pathStartOffset + importPath.length;

                // 解析路径并查找文件
                const resolvedPath = resolveSysMLPath(importPath, currentFilePath);
                const possiblePaths = [
                    resolvedPath,
                    `${resolvedPath}.sysml`,
                    `${resolvedPath}/index.sysml`
                ];
                const importedFile = otherFiles.find(file => possiblePaths.includes(file.path));

                if (!importedFile) {
                    // 路径错误
                    const startPos = model.getPositionAt(pathStartOffset);
                    const endPos = model.getPositionAt(pathEndOffset);
                    markers.push({
                        message: `无法解析SysML模块路径: ${importPath}`,
                        severity: monaco.MarkerSeverity.Error,
                        startLineNumber: startPos.lineNumber,
                        startColumn: startPos.column,
                        endLineNumber: endPos.lineNumber,
                        endColumn: endPos.column
                    });
                } else {
                    // 检查对象存在性
                    if (!checkObjectExists(importedFile.content, importName)) {
                        const startPos = model.getPositionAt(nameStartOffset);
                        const endPos = model.getPositionAt(nameEndOffset);
                        markers.push({
                            message: `模块中不存在对象: ${importName}`,
                            severity: monaco.MarkerSeverity.Error,
                            startLineNumber: startPos.lineNumber,
                            startColumn: startPos.column,
                            endLineNumber: endPos.lineNumber,
                            endColumn: endPos.column
                        });
                    }
                }
            }
        } catch (error) {
            console.error('路径验证失败:', error);
        } finally {
            // 将验证结果同步到输出面板
            const problems = markers.map(marker => ({
                severity: convertSeverity(marker.severity),
                message: marker.message,
                line: marker.startLineNumber,
                column: marker.startColumn
            }));
            outputStore.setProblems(problems);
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

// 路径验证
function isValidSysMLImport(importPath: string, currentFile: string | null, otherFiles: string[]): boolean {
    const resolvedPath = resolveSysMLPath(importPath, currentFile);
    return otherFiles.some(file =>
        file === resolvedPath ||
        file === `${resolvedPath}.sysml` ||
        file === `${resolvedPath}/index.sysml`
    );
}

// 检查文件内容是否包含对象定义
function checkObjectExists(content: string, objectName: string): boolean {
    const regex = /(package|block|enum|interface|part|port|connector|constraint|item|actor|valueType)\s+(\w+)/g;
    let match;
    while ((match = regex.exec(content)) !== null) {
        if (match[2] === objectName) return true;
    }
    return false;
}

// 路径解析
function resolveSysMLPath(importPath: string, currentFile: string | null): string {
    // 处理Windows路径
    const normalize = (path: string) => path.replace(/\\/g, '/');

    // 标准库路径
    if (importPath.startsWith('@sysml/')) {
        return normalize(`/sysml-stdlib/${importPath.slice(7)}`);
    }

    // 相对路径解析
    if (currentFile && importPath.startsWith('.')) {
        const baseDir = dirname(normalize(currentFile));
        let resolved = resolvePath(baseDir, normalize(importPath));

        // 自动尝试添加扩展名
        if (!resolved.endsWith('.sysml') && !resolved.includes('/')) {
            resolved = `${resolved}.sysml`;
        }

        return resolved;
    }

    // 绝对路径处理
    console.log("absolute")
    return normalize(importPath);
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

// 工具函数
function dirname(filePath: string): string {
    const lastSlashIndex = filePath.lastIndexOf('/');
    if (lastSlashIndex === -1) return '.'; // 如果没有斜杠，返回当前目录
    return filePath.slice(0, lastSlashIndex); // 返回最后一个斜杠之前的部分
}

function resolvePath(baseDir: string, importPath: string): string {
    // 处理相对路径（./ 或 ../）
    if (importPath.startsWith('./')) {
        return `${baseDir}/${importPath.slice(2)}`; // 去掉 './' 后拼接
    }
    if (importPath.startsWith('../')) {
        const segments = baseDir.split('/');
        let level = 0;
        while (importPath.startsWith('../')) {
            importPath = importPath.slice(3); // 去掉 '../'
            level++;
        }
        return `${segments.slice(0, -level).join('/')}/${importPath}`; // 返回上级目录并拼接
    }
    // 处理绝对路径
    return importPath;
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
