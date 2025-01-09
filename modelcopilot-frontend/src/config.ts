export const API_BASE_URL = 'http://localhost:8080';

export const sysMLV2defKeywords = [
    'action', 'allocation', 'analysis', 'attribute', 'binding', 'calc', 'case', 'comment', 'concern',
    'connection', 'constraint', 'def', 'doc', 'enum', 'flow', 'interface', 'item', 'metadata', 'objective',
    'occurrence', 'package', 'part', 'port', 'ref', 'rendering', 'rep', 'requirement', 'snapshot', 'state',
    'subject', 'succession', 'timeslice', 'transition', 'verification', 'view', 'viewpoint'
  ]

export const sysMLV2keywords = ['about', 'abstract', 'accept', 'action', 'actor', 'after', 'alias', 'all', 'allocate', 'allocation',
    'analysis', 'and', 'as', 'assert', 'assign', 'assume', 'at', 'attribute', 'bind', 'binding', 'by',
    'calc', 'case', 'comment', 'concern', 'connect', 'connection', 'constraint', 'decide', 'def', 'default',
    'defined', 'dependency', 'derived', 'do', 'doc', 'else', 'end', 'entry', 'enum', 'event', 'exhibit',
    'exit', 'expose', 'filter', 'first', 'flow', 'for', 'fork', 'frame', 'from', 'hastype', 'if', 'implies',
    'import', 'in', 'include', 'individual', 'inout', 'interface', 'istype', 'item', 'join', 'language',
    'library', 'locale', 'loop', 'merge', 'message', 'meta', 'metadata', 'nonunique', 'not', 'objective',
    'occurrence', 'of', 'or', 'ordered', 'out', 'package', 'parallel', 'part', 'perform', 'port', 'private',
    'protected', 'public', 'readonly', 'redefines', 'ref', 'references', 'render', 'rendering', 'rep',
    'require', 'requirement', 'return', 'satisfy', 'send', 'snapshot', 'specializes', 'stakeholder',
    'standard', 'state', 'subject', 'subsets', 'succession', 'then', 'timeslice', 'to', 'transition',
    'until', 'use', 'variant', 'variation', 'verification', 'verify', 'via', 'view', 'viewpoint', 'when',
    'while', 'xor']

export const typeIconMap: Record<string, string> = {
    'directory': '📁',
    'file': '📄',
    'structure': 'ㄴ',//🔧
    'Part': 'Ⓟ',//📦
    'PartDefinition': 'Ⓟ',//📋
    'Attribute': 'Ⓐ',//🏷️
    'AttributeUsage': 'Ⓐ',//🏷️
    'Namespace': '🕮',//🏠
    'Package': '🗀',
}

// 库文件内容
export const sysMLV2Lib = `
package goods {
    part def Product {
        attribute name: String;
        attribute price: Real;
        attribute quantity: Integer;
    }
    part def Inventory {
        part products: Product[*];
        attribute totalValue: Real;
    }
    part def Order {
        part items: Product[*];
        attribute orderDate: Date;
        attribute status: String;
    }
}
`
