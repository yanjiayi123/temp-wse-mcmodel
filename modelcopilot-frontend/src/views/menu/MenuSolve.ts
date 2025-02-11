import { defineStore } from 'pinia'
import { layoutSolve } from '@/components/layout/LayoutSolve'

export const menuSolve = defineStore('menu', () => {
  // 此处定义各种方法/变量

  // 专门用于开发测试的函数，可以点击menu中的测试按钮触发测试，
  // 也可以从其他模块引用该函数，用过其他模块的按钮触发测试，可以自由添加传递参数
  const menuTest = (/* 此处用于传递需要的参数 */) => {
    console.log("begin test")
    // 此处可以调用其他ts文件内的函数来实现调试，
    // 对于需要未实现模块中的数据传递的，可以参考原项目代码的数据形式，写一个固定的数据类型
    layoutSolve().diagramIndent()
    console.log("end test")
  }
  return {
    // 此处返回上面定义的方法/变量
    menuTest,
  }
})