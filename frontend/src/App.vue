<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="header-left">
            <el-button v-if="isMobile" text size="large" @click="drawerVisible = true" class="menu-toggle">
              <el-icon><Menu /></el-icon>
            </el-button>
            <h1>🛡️ {{ $t('nav.home') }}</h1>
          </div>
          <el-dropdown @command="handleLanguageChange" class="lang-switcher">
            <span class="el-dropdown-link">
              🌐 {{ $t(`lang.${locale}`) }} <el-icon><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="zh">🇨🇳 {{ $t('lang.zh') }}</el-dropdown-item>
                <el-dropdown-item command="en">🇺🇸 {{ $t('lang.en') }}</el-dropdown-item>
                <el-dropdown-item command="zh-TW">🇹🇼 {{ $t('lang.zh-TW') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-container>
        <!-- 移动端汉堡菜单按钮 -->
        <el-drawer v-model="drawerVisible" :title="$t('nav.settings')" direction="ltr" size="250px" class="mobile-drawer">
          <el-menu
            :default-active="activeMenu"
            background-color="#545c64"
            text-color="#fff"
            active-text-color="#ffd04b"
            router
            @select="drawerVisible = false"
          >
            <el-menu-item index="/">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ $t('nav.home') }}</span>
            </el-menu-item>
            <el-menu-item index="/blacklist">
              <el-icon><UserFilled /></el-icon>
              <span>{{ $t('nav.blacklist') }}</span>
            </el-menu-item>
            <el-menu-item index="/scan">
              <el-icon><Search /></el-icon>
              <span>{{ $t('nav.batchScan') }}</span>
            </el-menu-item>
          </el-menu>
        </el-drawer>
        
        <!-- 桌面端侧边栏 -->
        <el-aside width="200px" class="desktop-aside">
          <el-menu
            :default-active="activeMenu"
            background-color="#545c64"
            text-color="#fff"
            active-text-color="#ffd04b"
            router
          >
            <el-menu-item index="/">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ $t('nav.home') }}</span>
            </el-menu-item>
            <el-menu-item index="/blacklist">
              <el-icon><UserFilled /></el-icon>
              <span>{{ $t('nav.blacklist') }}</span>
            </el-menu-item>
            <el-menu-item index="/scan">
              <el-icon><Search /></el-icon>
              <span>{{ $t('nav.batchScan') }}</span>
            </el-menu-item>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view />
        </el-main>
      </el-container>
      <el-footer>
        <p>AML Scanner v1.0 | Powered by Lucene + Vue</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script>
import { UserFilled, Search, OfficeBuilding, ArrowDown, Menu } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'

export default {
  name: 'App',
  components: {
    UserFilled,
    Search,
    OfficeBuilding,
    ArrowDown,
    Menu
  },
  data() {
    return {
      isMobile: false,
      drawerVisible: false
    }
  },
  setup() {
    const { locale } = useI18n()
    return { locale }
  },
  mounted() {
    this.checkMobile()
    window.addEventListener('resize', this.checkMobile)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.checkMobile)
  },
  computed: {
    activeMenu() {
      return this.$route.path
    }
  },
  methods: {
    checkMobile() {
      this.isMobile = window.innerWidth <= 768
    },
    handleLanguageChange(lang) {
      this.locale = lang
      localStorage.setItem('locale', lang)
      this.$message.success('Language switched successfully')
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  min-height: 100vh;
}

.el-container {
  min-height: 100vh;
}

.el-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  height: 60px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.el-header h1 {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.lang-switcher {
  margin-left: 20px;
}

.lang-switcher .el-dropdown-link {
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.lang-switcher .el-dropdown-link:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.lang-switcher .el-icon {
  font-size: 14px;
}

.desktop-aside {
  background-color: #545c64;
  color: #fff;
  min-height: calc(100vh - 120px);
}

.desktop-aside .el-menu {
  border-right: none;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.menu-toggle {
  color: white;
  padding: 5px;
}

.menu-toggle:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.mobile-drawer .el-menu {
  border-right: none;
}

/* 移动端适配 */
@media screen and (max-width: 768px) {
  .desktop-aside {
    display: none !important;
  }
  
  .header-left h1 {
    font-size: 18px;
  }
  
  .lang-switcher .el-dropdown-link {
    font-size: 12px;
  }
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
}

.el-footer {
  background-color: #545c64;
  color: #fff;
  text-align: center;
  line-height: 60px;
  height: 60px;
}
</style>
