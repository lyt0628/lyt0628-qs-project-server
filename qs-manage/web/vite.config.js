import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';
import path from 'path';

// 读取环境变量等（根据需求）
// 自定义插件（按需保留）

export default defineConfig({
  base: '/', // 根据实际情况调整
  plugins: [
    vue({
      template: {
        compilerOptions: {
          isCustomElement: tag => tag.startsWith('th:'), // 兼容Thymeleaf标签
          whitespace: 'preserve',

        }
      }
    })
    // 其他插件（Tailwind、图标、图片处理等）
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'web'),
      // 其他别名
    },
  },
  server:{
    cors: false,
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
  build: {
    outDir: '../src/main/resources/',
    assetsDir: 'static',
    sourcemap: true,
    manifest: true,
    rollupOptions: {
      input: {
        main: path.resolve(__dirname, 'src/main.js'),
        // 其他入口
      },
    },
  },
});
