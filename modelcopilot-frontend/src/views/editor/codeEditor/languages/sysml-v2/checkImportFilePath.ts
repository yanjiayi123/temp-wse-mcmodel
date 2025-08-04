import * as monaco from 'monaco-editor';
import { menuSolve } from '@/views/menu/MenuSolve';
import { codeEditorSolve } from '@/views/editor/codeEditor/CodeEditorSolve'
import { outputSolve } from '@/views/output/OutputSolve';
import { getLibrary, type LibraryDto } from '@/views/menu/api';
import {type TextModelDto} from '@/views/menu/api';
import { toRaw } from 'vue'

export interface fileInfo {
    path: string; // 文件路径
    content: string; // 文件内容
}

type SysMLType =
    'package' | 'block' | 'item' | 'part' | 'interface' | 'enum' | 'actor' |
    'valueType' | 'port' | 'connector' | 'constraint' | 'analysis' | 'event' |
    'state' | 'transition' | 'view' | 'viewpoint' | 'requirement' | 'case' |
    'objective' | 'metadata' | 'render' | 'exhibit' | 'attribute' | 'action' |
    'occurrence' | 'flow' | 'message' | 'verify' | 'variant' | 'alias' | null;

export function removeCommentsWithMapping(original: string): { cleaned: string, mapping: number[] } {
    let cleaned = '';
    const mapping: number[] = [];
    let i = 0;
    while (i < original.length) {
        // 处理多行注释
        if (original.substr(i, 2) === '/*') {
            i += 2;
            while (i < original.length && original.substr(i, 2) !== '*/') {
                i++;
            }
            i += 2; // 跳过*/
            continue;
        }

        // 处理单行注释
        if (original.substr(i, 2) === '//') {
            while (i < original.length && original[i] !== '\n') {
                i++;
            }
            continue;
        }

        // 记录有效字符
        cleaned += original[i];
        mapping.push(i);
        i++;
    }

    return { cleaned, mapping };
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
            let allFiles = await menuStore.getAllProjectFiles(); // 获取所有项目文件
            allFiles = allFiles.filter(p => p.path.endsWith('sysml'));

            // 构建所有文件的结构树
            const fileStructures = new Map<string, NamespaceStructure>();
            for (const file of allFiles) {
                const { cleaned: modifiedContent, mapping: mappingPos } = removeCommentsWithMapping(file.content);
                fileStructures.set(file.path, parseStructure(modifiedContent, mappingPos));
            }

            const filteredFiles = allFiles.filter(file => file.path !== currentFile.path);
            const lastFile = allFiles.filter(file => file.path === currentFile.path);
            // 将目标文件添加到数组末尾
            const fileList = [...filteredFiles, lastFile[0]];

            addImportStructure(fileStructures, fileList)

            const rawContent = toRaw(model).getValue();

            const { cleaned: content, mapping } = removeCommentsWithMapping(rawContent);


            // 匹配SysML v2导入语句（支持通配符和别名）
            const importRegex = /import\s+((?:['"][^'"]*['"]|[\w*]+)(?:::((?:['"][^'"]*['"]|[\w*]+)))*)\s*(?:as\s+\w+)?\s*;/g;
            let match;

            while ((match = importRegex.exec(content))) {
                const fullImport = match[0];
                const importPath = match[1];
                const importPosition = mapping[match.index];

                // 解析路径部分（支持带引号的每个段）
                const pathParts = parseImportPath(importPath);

                // 计算错误位置（需要更精确的位置计算）
                const pathStart = match.index + fullImport.indexOf(importPath);
                const pathEnd = pathStart + importPath.length;

                const rawStart = mapping[pathStart];
                const rawEnd = mapping[pathEnd - 1] + 1; // 包含最后一个字符

                const startPos = model.getPositionAt(rawStart);
                const endPos = model.getPositionAt(rawEnd);

                const foundInCurrentFile = [
                    currentFile.path
                ].find(filePath =>
                    checkPathInStructure(fileStructures.get(filePath)!, pathParts, true, importPosition)
                );

                let foundInOtherFile = false;

                if (!foundInCurrentFile) {
                    const otherFiles = [
                        ...allFiles.filter(f => f.path != currentFile.path),
                    ].map(f => f.path);

                    foundInOtherFile = otherFiles.find(filePath => {
                        const structure = fileStructures.get(filePath);
                        return structure ? checkPathInStructure(structure, pathParts) : false;
                    }) !== undefined;
                }

                let foundInLibrary = false;

                if (!foundInCurrentFile && !foundInOtherFile) {
                    const library = await getLibrary('sysmlv2');
                    foundInLibrary = checkLibrary(library, pathParts);
                }

                if (!foundInCurrentFile && !foundInOtherFile && !foundInLibrary) {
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
                severity: convertSeverity(marker.severity) as 'error' | 'warning' | 'info',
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

// 对代码中的comment进行过滤，防止在建树或import路径检查的语句匹配过程中匹配到comment
export function removeComments(content: string): string {
    // 移除多行注释 /* ... */
    let cleaned = content.replace(/\/\*[\s\S]*?\*\//g, '');

    // 移除单行注释 //
    cleaned = cleaned.replace(/\/\/.*$/gm, '');

    return cleaned;
}

// 命名空间结构表示
export interface NamespaceStructure {
    children: Map<string, NamespaceStructure>;
    childrenNum: number;
    aliases: Map<string, string>;
    type: SysMLType; // 元素类型
    startPos: number;
    endPos: number;
}

interface CheckContext {
    isBacktracking: boolean;
    foundInScope: boolean;
    targetPath: string[];
    currentPath: NamespaceStructure[];
}

function addImportStructure(
    fileStructures: Map<string, NamespaceStructure>,
    allFiles: TextModelDto[],
): void {
    for (const file of allFiles) {
        const { cleaned: content, mapping } = removeCommentsWithMapping(file.content);
        const structure: NamespaceStructure | undefined = fileStructures.get(file.path);
        if (!structure) continue;
        const importRegex = /import\s+((?:['"][^'"]*['"]|[\w*]+)(?:::((?:['"][^'"]*['"]|[\w*]+)))*)\s*(?:as\s+\w+)?\s*;/g;
        let match;

        while ((match = importRegex.exec(content))) {
            const importPath = match[1];
            const importPosition = mapping[match.index];

            const pathParts = parseImportPath(importPath);
            let currentPath: NamespaceStructure[] = [structure];
            let isFatherNode = false;
            let currentNode = structure;
            let i = 0
            while (!isFatherNode) {
                let found = false;
                let childRec = 0;
                for (let [key, tmpNode] of currentNode.children) {
                    childRec += 1;
                    if (tmpNode.startPos < importPosition && tmpNode.endPos >= importPosition) {
                        currentNode = tmpNode;
                        found = true;
                        currentPath.push(tmpNode)
                        break;
                    }
                    if (currentNode.childrenNum <= childRec) {
                        break;
                    }
                }
                if (!found) {
                    isFatherNode = true;
                    const fatherNode = currentNode;
                }
                i += 1;
                if (i >= 300) {
                    break;
                }
            }
            if (currentPath.length > 1) {
                let check = false;
                // const emptyNode: NamespaceStructure = { children: new Map(), aliases: new Map(), type: null, startPos:0, endPos:0 };
                // check = tryMatchRemainingPath(currentPath[currentPath.length - 1], emptyNode, context.targetPath, node, context, importPosition);

                //先检查alias，有就新建path，用于验证
                //父节点alias如果匹配，换掉path，用while，check，每一遍根据alias更新path，不对就break，对就改check
                //for上级节点，用while进行一样的查找替换
                //找其他文件
                let i = 0
                let newPath = pathParts
                let currentNode = currentPath[currentPath.length - 1];
                while (!check) {
                    if (currentNode.aliases.has(newPath[i])) {
                        const aliasTarget = currentNode.aliases.get(newPath[i])!;
                        const aliasParts = parseImportPath(aliasTarget);
                        newPath = [
                            ...newPath.slice(0, i), // 已经处理的部分
                            ...aliasParts,                 // 别名解析后的路径
                            ...newPath.slice(i + 1)  // 剩余未处理的部分
                        ];
                    }
                    if (i == newPath.length - 1) {
                        if (currentNode.children.has(newPath[i]) && !currentPath[currentPath.length - 1].children.has(newPath[i])) {
                            const childNode = currentNode.children.get(newPath[i]);
                            if (childNode) {
                                currentPath[currentPath.length - 1].children.set(newPath[i], childNode);
                                check = true;
                            }
                        }
                    } else if (i == newPath.length - 2 && newPath[newPath.length - 1] == '*') {//**?
                        const childNode = currentNode.children.get(newPath[i]);
                        if (childNode) {
                            childNode.children.forEach((value, key) => {
                                if (!currentPath[currentPath.length - 1].children.has(key)) {
                                    currentPath[currentPath.length - 1].children.set(key, value);
                                }
                            });
                            childNode.aliases.forEach((value, key) => {
                                if (!currentPath[currentPath.length - 1].aliases.has(key)) {
                                    currentPath[currentPath.length - 1].aliases.set(key, value);
                                }
                            })
                            check = true;
                        }
                    }
                    if (currentNode.children.has(newPath[i]) && check == false) {
                        currentNode = currentNode.children.get(newPath[i])!;
                        i += 1;
                    } else {
                        break;
                    }
                }
                if (check) {
                    continue;
                }
                for (let j = currentPath.length - 2; j >= 0; j--) {
                    let i = 0
                    let check = false;
                    let newPath = pathParts
                    let currentNode = currentPath[j];
                    while (!check) {
                        if (currentNode.aliases.has(newPath[i])) {
                            const aliasTarget = currentNode.aliases.get(newPath[i])!;
                            const aliasParts = parseImportPath(aliasTarget);
                            newPath = [
                                ...newPath.slice(0, i), // 已经处理的部分
                                ...aliasParts,                 // 别名解析后的路径
                                ...newPath.slice(i + 1)  // 剩余未处理的部分
                            ];
                        }
                        if (i == newPath.length - 1) {
                            if (currentNode.children.has(newPath[i]) && !currentPath[currentPath.length - 1].children.has(newPath[i])) {
                                const childNode = currentNode.children.get(newPath[i]);
                                if (childNode) {
                                    currentPath[currentPath.length - 1].children.set(newPath[i], childNode);
                                    check = true;
                                }
                            }
                        } else if (i == newPath.length - 2 && newPath[newPath.length - 1] == '*') {//**?
                            const childNode = currentNode.children.get(newPath[i]);
                            if (childNode) {
                                childNode.children.forEach((value, key) => {
                                    if (!currentPath[currentPath.length - 1].children.has(key)) {
                                        currentPath[currentPath.length - 1].children.set(key, value);
                                    }
                                });
                                childNode.aliases.forEach((value, key) => {
                                    if (!currentPath[currentPath.length - 1].aliases.has(key)) {
                                        currentPath[currentPath.length - 1].aliases.set(key, value);
                                    }
                                })
                                check = true;
                            }
                        }
                        if (currentNode.children.has(newPath[i]) && check == false && currentNode.children.get(newPath[i]) != currentPath[j + 1]) {
                            currentNode = currentNode.children.get(newPath[i])!;
                            i += 1;
                        } else {
                            break;
                        }
                    }
                    if (check) {
                        break;
                    }
                }
                if (check) {
                    continue;
                }
                //其他文件
                for (const [path, node] of fileStructures) {
                    if (path != file.path) {
                        let i = 0
                        let check = false;
                        let newPath = pathParts
                        let currentNode = node;
                        while (!check) {
                            if (currentNode.aliases.has(newPath[i])) {
                                const aliasTarget = currentNode.aliases.get(newPath[i])!;
                                const aliasParts = parseImportPath(aliasTarget);
                                newPath = [
                                    ...newPath.slice(0, i), // 已经处理的部分
                                    ...aliasParts,                 // 别名解析后的路径
                                    ...newPath.slice(i + 1)  // 剩余未处理的部分
                                ];
                            }
                            if (i == newPath.length - 1) {
                                if (currentNode.children.has(newPath[i]) && !currentPath[currentPath.length - 1].children.has(newPath[i])) {
                                    const childNode = currentNode.children.get(newPath[i]);
                                    if (childNode) {
                                        currentPath[currentPath.length - 1].children.set(newPath[i], childNode);
                                        check = true;
                                    }
                                }
                            } else if (i == newPath.length - 2 && newPath[newPath.length - 1] == '*') {//**?
                                const childNode = currentNode.children.get(newPath[i]);
                                if (childNode) {
                                    childNode.children.forEach((value, key) => {
                                        if (!currentPath[currentPath.length - 1].children.has(key)) {
                                            currentPath[currentPath.length - 1].children.set(key, value);
                                        }
                                    });
                                    childNode.aliases.forEach((value, key) => {
                                        if (!currentPath[currentPath.length - 1].aliases.has(key)) {
                                            currentPath[currentPath.length - 1].aliases.set(key, value);
                                        }
                                    })
                                    check = true;
                                }
                            }
                            if (currentNode.children.has(newPath[i]) && check == false) {
                                currentNode = currentNode.children.get(newPath[i])!;
                                i += 1;
                            } else {
                                break;
                            }
                        }
                        if (check) {
                            break;
                        }
                    }
                }
            }
        }
    }
}

function checkPathInStructure(
    structure: NamespaceStructure,
    pathParts: string[],
    isCurrentFile: boolean = false,
    importPosition?: number
): boolean {
    if (!isCurrentFile) {
        // 非当前文件保持原有检查逻辑
        return simplePathCheck(structure, pathParts);
    }
    // 当前文件使用增强检查
    const context: CheckContext = {
        isBacktracking: false,
        foundInScope: false,
        targetPath: pathParts,
        currentPath: [] as NamespaceStructure[]
    };

    return enhancedStructureCheck(structure, context, importPosition || 0);
}

function checkLibrary(
    libraryRootNode: LibraryDto,
    pathParts: string[]
) {
    let current = libraryRootNode;
    let i = 0;
    for (const part of pathParts) {
        let foundInScope = false;
        for (const node of current.children) {
            if (node.name == part) {
                foundInScope = true;
                current = node;
                break;
            }
        }
        if (!foundInScope) {
            if ((part === '*' || part === '**') && i === pathParts.length - 1) {
                return true;
            } else if (i === pathParts.length - 2) {
                if (part === '*' && pathParts[pathParts.length - 1] === '**') {
                    return true;
                }
            }
            return false;
        }
        i += 1;
    }
    return true;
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
                // 跳过可能的分隔符（需要检查后续字符）
                if (i + 1 < importPath.length && importPath[i+1] === ':' && importPath[i+2] === ':') {
                    i += 2; // 跳过::
                }
                continue;
            }
            current += char;
        } else {
            if (char === '"' || char === "'") {
                inQuote = true;
                quoteChar = char;
                current = ''; // 开始新段落后重置current
                continue;
            }

            // 处理双冒号分隔符
            if (char === ':' && i + 1 < importPath.length && importPath[i+1] === ':') {
                if (current) parts.push(current);
                current = '';
                i++; // 跳过第二个冒号
                continue;
            }

            current += char;
        }
    }

    // 处理最后一个段落
    if (current) parts.push(current.trim());

    // 过滤空字符串并标准化结果
    return parts.filter(p => p.length > 0).map(p =>
        p.replace(/^['"]+|['"]+$/g, '') // 去除首尾残留引号
    );
}

// 解析文件结构
export function parseStructure(modifiedContent: string, mappingPos: number[]): NamespaceStructure {
    const root: NamespaceStructure = { children: new Map(), childrenNum:0, aliases: new Map(), type: null, startPos:0, endPos: mappingPos.length > 0 ? mappingPos[mappingPos.length - 1] : 0 };
    const stack: NamespaceStructure[] = [root];
    let rec = 0;

    // 匹配嵌套结构
    const combinedRegex = /({)|(})|(?<!\w)(?<type>package|block|item|part|interface|enum|actor|valueType|port|connection|constraint|analysis|event|state|transition|view|viewpoint|requirement|case|objective|metadata|render|exhibit|attribute|action|occurrence|flow|message|verify|variant|alias)\b\s*(?:def\s+)?(?:(?:<\s*(?<quoteShort>['"])(?<shortNameQuoted>(?:\\\k<quoteShort>|.)*?)\k<quoteShort>\s*>)\s*)?(?:(?<quote>["'])(?<nameQuoted>(?:\\\k<quote>|.)*?)\k<quote>|(?<name>[\w-]+))(?:[^;{]*?)(?<terminator>[;{])/g;
    //const combinedRegex = /({)|(})|(?<!\w)(?<type>package|block|item|part|interface|enum|actor|valueType|port|connection|constraint|analysis|event|state|transition|view|viewpoint|requirement|case|objective|metadata|render|exhibit|attribute|action|occurrence|flow|message|verify|variant|alias)\b\s*(?:def\s+)?(?:(?<quote>["'])(?<nameQuoted>(?:\\\k<quote>|.)*?)\k<quote>|(?<name>[\w-]+))(?:[^;{]*?)(?<terminator>[;{])/g;
    let match;

    while ((match = combinedRegex.exec(modifiedContent)) !== null) {
        // 处理结构闭合
        if (match[1]) { // 匹配到 {
            rec = rec + 1;
            continue; // 已经在元素处理中处理过
        } else if (match[2]) { // 匹配到 }
            if (rec > 0) {
                rec = rec - 1;
            } else {
                if (stack.length > 1) {
                    let tmp = stack.pop();
                    if (tmp) {
                        tmp.endPos = mappingPos[match.index];
                    }
                }
            }
            continue;
        }

        // 处理元素定义
        const type = match.groups?.type as SysMLType;
        const rawShortName = match.groups?.shortNameQuoted;
        const rawName = match.groups?.nameQuoted || match.groups?.name;
        const terminator = match.groups?.terminator;
        const pos1 = mappingPos[match.index];
        const pos2 = mappingPos[match.index];
        if (!type || !rawName) continue;

        // 处理转义字符
        const unescape = (str: string) => str
            .replace(/\\"/g, '"')
            .replace(/\\'/g, "'");

        const name = rawName ? unescape(rawName) : unescape(rawShortName!);

        // 处理别名定义
        if (type === 'alias') {
            // 从内容中提取别名目标
            const aliasTargetMatch = /for\s+((?:(?:['"][^'"]*['"]|[\w]+)(?:::(?:['"][^'"]*['"]|[\w]+))*))/.exec(match[0]);
            if (aliasTargetMatch) {
                const aliasTarget = aliasTargetMatch[1];
                const currentScope = stack[stack.length - 1];
                currentScope.aliases.set(name, aliasTarget);
            }
            if (terminator === '{') {
                rec = rec + 1;
            }
            continue; // 跳过节点创建
        }

        const current = stack[stack.length - 1];
        const newNode: NamespaceStructure = {
            children: new Map(),
            childrenNum: 0,
            aliases: new Map(),
            type: type,
            startPos: pos1,
            endPos: pos2,
        };
        current.children.set(name, newNode);
        current.childrenNum += 1;

        // 处理结构开始
        if (terminator === '{') {
            stack.push(newNode);
        }
    }

    return root;
}

// 检查路径是否存在结构树中
function simplePathCheck(
    structure: NamespaceStructure,
    pathParts: string[]
): boolean {
    let current = structure;
    let i = 0;
    for (const part of pathParts) {
        // 先检查别名
        if (current.aliases.has(part)) {
            const aliasTarget = current.aliases.get(part)!;
            const aliasParts = parseImportPath(aliasTarget);
            return simplePathCheck(current, [...aliasParts, ...pathParts.slice(i + 1)]);
        }

        // 再检查子节点
        if (!current.children.has(part)) {
            if ((part === '*' || part === '**') && i === pathParts.length - 1) {
                return true;
            } else if (i === pathParts.length - 2) {
                if (part === '*' && pathParts[pathParts.length - 1] === '**') {
                    return true;
                }
            }
            return false;
        }
        current = current.children.get(part)!;
        i += 1;
    }
    return true;
}

function enhancedStructureCheck(
    node: NamespaceStructure,
    context: CheckContext,
    importPosition: number,
): boolean {
    let currentPath: NamespaceStructure[] = [node];
    let isFatherNode = false;
    let currentNode = node;

    while (!isFatherNode) {
        let found = false;
        let childRec = 0;
        for (let [key, tmpNode] of currentNode.children) {
            childRec += 1;
            if (tmpNode.startPos < importPosition && tmpNode.endPos >= importPosition) {
                currentNode = tmpNode;
                found = true;
                currentPath.push(tmpNode)
                break;
            }
            if (currentNode.childrenNum <= childRec) {
                break;
            }
        }
        if (!found) {
            isFatherNode = true;
            const fatherNode = currentNode;
        }
    }
    //回溯，第一次出来到这里时，context记录的curentpath最后是import父节点,从父节点的父节点开始，匹配路径
    context.currentPath = currentPath;
    if (currentPath === null) return false;

    if (currentPath.length <= 1) {
        return simplePathCheck(node, context.targetPath);
    } else {
        let check = false;
        const emptyNode: NamespaceStructure = { children: new Map(), childrenNum:0, aliases: new Map(), type: null, startPos:0, endPos:0 };
        check = tryMatchRemainingPath(currentPath[currentPath.length - 1], emptyNode, context.targetPath, node, context, importPosition);
        if (check === true) {
            return true
        }

        for (let j = currentPath.length - 2; j >= 0; j--) {
            check = tryMatchRemainingPath(currentPath[j], currentPath[j + 1], context.targetPath, node, context, importPosition);
            if (check) {
                return true;
            }
        }
    }
    return false;
}

// 尝试匹配剩余路径
function tryMatchRemainingPath(
    fatherNode: NamespaceStructure,
    sonNode: NamespaceStructure,
    remainingPath: string[],
    node: NamespaceStructure,
    context: CheckContext,
    importPosition: number,
): boolean {
    let current = fatherNode;
    let i = 0;
    for (const part of remainingPath) {
        // 先检查别名
        if (current.aliases.has(part)) {
            const aliasTarget = current.aliases.get(part)!;
            const aliasParts = parseImportPath(aliasTarget);
            const newPath = [
                ...remainingPath.slice(0, i), // 已经处理的部分
                ...aliasParts,                 // 别名解析后的路径
                ...remainingPath.slice(i + 1)  // 剩余未处理的部分
            ];
            const newContext: CheckContext = {
                isBacktracking: false,
                foundInScope: false,
                targetPath: newPath,
                currentPath: [] as NamespaceStructure[]
            };
            return enhancedStructureCheck(node, newContext, importPosition);
        }

        // 再检查子节点
        if (current.children.has(part) && current.children.get(part) !== sonNode) {

            current = current.children.get(part)!;
        } else {
            if ((part === '*' || part === '**') && i === remainingPath.length - 1) {
                return true;
            } else if (i === remainingPath.length - 2) {
                if (part === '*' && remainingPath[remainingPath.length - 1] === '**') {
                    return true;
                }
            }
            return false;
        }
        i += 1;
    }
    return true;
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
    let timer: ReturnType<typeof setTimeout>;
    const wrappedFn = (...args: any[]) => {
        clearTimeout(timer);
        timer = setTimeout(() => fn(...args), delay);
    };
    wrappedFn.cancel = () => clearTimeout(timer); // 暴露取消方法
    return wrappedFn;
};