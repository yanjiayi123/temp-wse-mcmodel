import { ref, onMounted } from 'vue';

// 主题颜色设置函数
export function useTheme() {
  const isDark = ref(false);

  onMounted(() => {
    const savedTheme = localStorage.getItem('theme') || 'light';
    isDark.value = savedTheme === 'dark';
    document.body.classList.toggle('dark-theme', isDark.value);
  });

  const toggleTheme = () => {
    isDark.value = !isDark.value;
    document.body.classList.toggle('dark-theme');
    localStorage.setItem('theme', isDark.value ? 'dark' : 'light');
  };


  return { isDark, toggleTheme };
}