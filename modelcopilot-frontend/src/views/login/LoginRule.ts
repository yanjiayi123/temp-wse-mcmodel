export const rules={
    email: [
        { required: true, message: 'please input email', trigger: 'blur' },
        { pattern: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'incorrect email formatting', trigger: 'blur'},
    ],
    password: [
        { required: true, message: 'please input password', trigger: 'blur' },
        { min: 6, max: 20, message: '6-20 characters in length', trigger: 'blur' },
    ],
    name: [
        { required: true, message: 'please input name', trigger: 'blur' },
        { min: 2, max: 20, message: '2-20 characters in length', trigger: 'blur' },
    ],
    repeat: [
        { required: true, message: 'please repeat password', trigger: 'blur' },
        { min: 6, max: 20, message: '6-20 characters in length', trigger: 'blur' },
    ],
}