import pluginVue from 'eslint-plugin-vue'
import vueTsEslintConfig from '@vue/eslint-config-typescript'
import skipFormatting from '@vue/eslint-config-prettier/skip-formatting'

export default [
    {
        name: 'app/files-to-lint',
        files: ['**/*.{ts,mts,tsx,vue}'],
    },

    {
        name: 'app/files-to-ignore',
        ignores: [
            '**/dist/**',
            '**/dist-ssr/**',
            '**/coverage/**',
            '**/node_modules/**',
            '**/public/**',
            '.idea/**',
            '.vscode/**',
            '*.md',
            'docs/**',
        ],
    },

    ...pluginVue.configs['flat/essential'],
    ...vueTsEslintConfig(),

    {
        // 项目特定规则
        rules: {
            // 允许使用 any 的少数场景（避免矫枉过正）
            '@typescript-eslint/no-explicit-any': 'warn',

            // shadcn-vue 的合法模式：空 interface 仅用于继承父组件类型
            '@typescript-eslint/no-empty-object-type': [
                'error',
                {allowInterfaces: 'with-single-extends'},
            ],

            // Vue 多词组件名（小程序例外）
            'vue/multi-word-component-names': 'off',

            // 允许 v-html（按需使用）
            'vue/no-v-html': 'off',

            // 允许 console（开发期调试常用；生产环境由构建工具去除）
            'no-console': 'off',

            // 未使用变量用 warn 而非 error（避免卡开发）
            '@typescript-eslint/no-unused-vars': [
                'warn',
                {
                    argsIgnorePattern: '^_',
                    varsIgnorePattern: '^_',
                    caughtErrorsIgnorePattern: '^_',
                },
            ],
        },
    },

    skipFormatting,
]