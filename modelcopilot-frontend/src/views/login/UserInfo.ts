import { defineStore } from 'pinia'
import { type UserDto } from '@/views/menu/api'
import { sha256 } from 'js-sha256'

export const userSolve = defineStore('user', {
    state: () => ({
        // TODO:用户偏好信息后续可在LayoutView载入前与左上角LOGO设置同步绑定
        // 以前端种类检测后端偏好属性是否齐全并补充同步至数据库
        // 同时为fileOrFolder添加偏好属性，上传项目时直接将用户偏好赋值为文件默认偏好
        userInfo: {} as UserDto
    }),
    actions: {
        // 不可逆加密，盐值采用密码前八位，密码不足八位则后补0至四位
        async hashPassword(password: string): Promise<string> {
            const salt = (password.slice(0, 8)).padEnd(8, '0')
            const encoder = new TextEncoder()
            const data = encoder.encode(password + salt)
            const buffer = await sha256('SHA-256', data)
            // 将字节转换为两位表示的十六进制字符串
            return Array.from(new Uint8Array(buffer))
                .map(b => b.toString(16).padStart(2, '0'))
                .join('')
        }
    }
})