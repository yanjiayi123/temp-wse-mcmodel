// 模拟 FormData
class FormDataMock {
  constructor() {
    this.data = new Map();
  }
  
  append(key, value) {
    this.data.set(key, value);
  }
  
  get(key) {
    return this.data.get(key);
  }
  
  getAll(key) {
    return [this.data.get(key)];
  }
}

// 模拟 File
class FileMock {
  constructor(bits, name, options = {}) {
    this.bits = bits;
    this.name = name;
    this.type = options.type || '';
  }
}

// 设置全局变量
global.FormData = FormDataMock;
global.File = FileMock;
