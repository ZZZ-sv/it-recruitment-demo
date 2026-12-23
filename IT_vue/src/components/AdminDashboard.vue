<template>
  <div class="admin-dashboard">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-content">
        <div class="logo-section">
          <img src="/logo.png" alt="灵犀智聘" class="logo-img">
          <h2>灵犀智聘后台管理系统</h2>
        </div>
        <div class="user-section">
          <div class="user-info-dropdown" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
            <div class="user-avatar">
              <img :src="adminInfo.avatar || '/glytouxiang.png'" alt="管理员头像" class="avatar-img">
            </div>
            <span class="user-name">管理员</span>
            <div v-if="showDropdown" class="dropdown-menu">
              <div class="dropdown-item" @click="goToProfile">个人资料</div>
              <div class="dropdown-item" @click="goToChangePassword">修改密码</div>
              <div class="dropdown-item" @click="logout">退出登录</div>
            </div>
          </div>

        </div>
      </div>
    </div>

    <!-- 主体内容区域 -->
    <div class="dashboard-body">
      <!-- 侧边导航栏 -->
      <div class="sidebar">
        <div class="sidebar-menu">
          <div class="menu-item" :class="{ active: activeMenu === 'home' }" data-key="home" @click="switchMenu('home')">
            <div class="menu-icon"><img src="/xitongshouye.png" alt="系统首页" class="icon-img"></div>
            <span class="menu-text">系统首页</span>
          </div>
          <div class="menu-item" data-key="user" @click="toggleSubMenu('user')">
            <div class="menu-icon"><img src="/yonghugaunli.png" alt="用户管理" class="icon-img"></div>
            <span class="menu-text">用户管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.user }"></div>
          </div>
          <div v-if="expandedMenus.user" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'admin-info' }" data-key="admin-info" @click="switchSubMenu('admin-info')">管理员信息</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'company-info' }" data-key="company-info" @click="switchSubMenu('company-info')">企业信息</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'user-info' }" data-key="user-info" @click="switchSubMenu('user-info')">用户信息</div>
          </div>
          <div class="menu-item" data-key="info" @click="toggleSubMenu('info')">
            <div class="menu-icon"><img src="/xinxiguanli.png" alt="信息管理" class="icon-img"></div>
            <span class="menu-text">信息管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.info }"></div>
          </div>
          <div v-if="expandedMenus.info" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'industry-info' }" data-key="industry-info" @click="switchSubMenu('industry-info')">行业信息</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'job-info' }" data-key="job-info" @click="switchSubMenu('job-info')">职位信息</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'job-application' }" data-key="job-application" @click="switchSubMenu('job-application')">岗位投递</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'company-modification-audit' }" data-key="company-modification-audit" @click="switchSubMenu('company-modification-audit')">资质审核</div>
          </div>
          <div class="menu-item" data-key="system" @click="toggleSubMenu('system')">
            <div class="menu-icon"><img src="/xitongguanli.png" alt="系统管理" class="icon-img"></div>
            <span class="menu-text">系统管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.system }"></div>
          </div>
          <div v-if="expandedMenus.system" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'system-notice' }" data-key="system-notice" @click="switchSubMenu('system-notice')">系统公告</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'log-management' }" data-key="log-management" @click="switchSubMenu('log-management')">日志管理</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'feedback-management' }" data-key="feedback-management" @click="switchSubMenu('feedback-management')">意见反馈</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'carousel' }" data-key="carousel" @click="switchSubMenu('carousel')">轮播图管理</div>
          </div>
        </div>
      </div>

      <!-- 主内容区域 -->
      <div class="main-content">
        <div class="content-header">
          <h1>欢迎来到管理员后台</h1>
        </div>
        
        <div class="content-body">
          <div v-if="activeMenu === 'home'" class="home-content">
            <div class="stats-cards">
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/qiyeshuliang.png" alt="企业数量" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>企业数量</h3>
                  <p class="stat-number">{{ overview.companyCount || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/gangweishuliang.png" alt="岗位数量" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>岗位数量</h3>
                  <p class="stat-number">{{ overview.jobCount || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/yonghushuliang.png" alt="用户数量" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>用户数量</h3>
                  <p class="stat-number">{{ overview.userCount || 0 }}</p>
                </div>
              </div>
              <!-- 新增运营指标卡片 -->
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/huoyueyonghu.png" alt="今日活跃用户" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日活跃用户</h3>
                  <p class="stat-number">{{ overview.todayActiveUsers || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/xinzengyonghu.png" alt="今日新增用户" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日新增用户</h3>
                  <p class="stat-number">{{ overview.todayNewUsers || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/gangweitoudi.png" alt="今日投递" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日投递</h3>
                  <p class="stat-number">{{ overview.todayDeliveries || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/zaizhaogangwei.png" alt="总投递数" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>总投递数</h3>
                  <p class="stat-number">{{ overview.totalDeliveries || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/mianshizhuanhualv.png" alt="面试转化率" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>面试转化率</h3>
                  <p class="stat-number">{{ (overview.conversionRate?.interviewRate || 0).toFixed(2) }}%</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/ruzhulv.png" alt="企业入驻率" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>企业入驻率</h3>
                  <p class="stat-number">{{ (overview.entryRate?.entryRate || 0).toFixed(2) }}%</p>
                </div>
              </div>
              <!-- 新增卡片 -->
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/xinzengqiye.png" alt="今日新增企业" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日新增企业</h3>
                  <p class="stat-number">{{ overview.todayNewCompanies || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/huoyueqiye.png" alt="今日活跃企业" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日活跃企业</h3>
                  <p class="stat-number">{{ overview.todayActiveCompanies || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/xinzenggangwei.png" alt="今日新增岗位" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>今日新增岗位</h3>
                  <p class="stat-number">{{ overview.todayNewJobs || 0 }}</p>
                </div>
              </div>
            </div>
            
            <div class="charts-container">
              <div class="chart-item">
                <h3>行业岗位分布</h3>
                <div ref="industryChart" class="chart"></div>
              </div>
              <div class="chart-item">
                <h3>岗位投递热度</h3>
                <div ref="popularityChart" class="chart"></div>
              </div>
              <div class="chart-item full-width">
                <h3>近一个月投递走势</h3>
                <div ref="trendChart" class="chart"></div>
              </div>
              <!-- 新增运营图表 -->
              <div class="chart-item">
                <h3>平台活跃度趋势</h3>
                <div ref="activityChart" class="chart"></div>
              </div>
              <div class="chart-item">
                <h3>用户增长趋势</h3>
                <div ref="growthChart" class="chart"></div>
              </div>
              <div class="chart-item full-width">
                <h3>投递转化率分析</h3>
                <div ref="conversionChart" class="chart"></div>
              </div>
            </div>
          </div>
          <div v-else-if="activeMenu === 'profile'" class="profile-content">
            <h2>个人中心</h2>
            <div class="profile-form">
              <div class="profile-avatar">
                <div class="avatar-label">头像</div>
                <div class="avatar-upload-container">
                  <img :src="adminInfo.avatar || '/glytouxiang.png'" alt="管理员头像" class="avatar-img">
                  <div class="avatar-upload-overlay">
                    <input type="file" id="admin-avatar-upload" accept="image/*" @change="handleAdminAvatarUpload" style="display: none;">
                    <label for="admin-avatar-upload" class="upload-btn">更换头像</label>
                  </div>
                </div>
              </div>
              <div class="form-group">
                <label for="username">用户名</label>
                <input type="text" id="username" :value="adminInfo.username" readonly class="profile-input">
              </div>
              <div class="form-group">
                <label for="realName">真实姓名</label>
                <input type="text" id="realName" :value="adminInfo.realName" readonly class="profile-input">
              </div>
              <div class="form-group">
                <label for="role">角色</label>
                <input type="text" id="role" :value="adminInfo.role" readonly class="profile-input">
              </div>
              <div class="form-actions">
                <button @click="saveAdminProfile" class="save-btn">保存</button>
              </div>
            </div>
          </div>
          <div v-else-if="activeMenu === 'change-password'" class="change-password-content">
            <h2>修改密码</h2>
            <div class="profile-form">
              <div class="form-group">
                <label for="oldPassword" class="required">当前密码</label>
                <input type="password" id="oldPassword" v-model="passwordForm.oldPassword" class="profile-input" @blur="validatePasswordField('oldPassword', passwordForm.oldPassword)">
                <div v-if="passwordErrors.oldPassword" class="error-message">{{ passwordErrors.oldPassword }}</div>
              </div>
              <div class="form-group">
                <label for="newPassword" class="required">新密码</label>
                <input type="password" id="newPassword" v-model="passwordForm.newPassword" class="profile-input" @blur="validatePasswordField('newPassword', passwordForm.newPassword)">
                <div v-if="passwordErrors.newPassword" class="error-message">{{ passwordErrors.newPassword }}</div>
              </div>
              <div class="form-group">
                <label for="confirmPassword" class="required">确认密码</label>
                <input type="password" id="confirmPassword" v-model="passwordForm.confirmPassword" class="profile-input" @blur="validatePasswordField('confirmPassword', passwordForm.confirmPassword)">
                <div v-if="passwordErrors.confirmPassword" class="error-message">{{ passwordErrors.confirmPassword }}</div>
              </div>
              <div class="form-actions">
                <button @click="submitChangePassword" class="save-btn">保存修改</button>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'carousel'" class="carousel-management-content">
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="carouselSearchType" class="search-select">
                  <option value="title">标题</option>
                </select>
                <input 
                  type="text" 
                  v-model="carouselSearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleCarouselSearch"
                >
                <button @click="handleCarouselSearch" class="search-btn">搜索</button>
                <button @click="handleCarouselReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="openAddCarouselModal" class="add-btn">添加轮播图</button>
                <button @click="handleBatchDeleteCarousels" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <div v-if="carouselLoading" class="loading-indicator">
              <p>正在加载轮播图列表...</p>
            </div>
            
            <div v-else-if="carouselErrorMessage" class="error-message">
              {{ carouselErrorMessage }}
            </div>
            
            <div v-else class="carousel-list-table-container">
              <table class="carousel-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleSelectAllCarousels($event)" :checked="selectedCarousels.length === carouselList.length && carouselList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>标题</th>
                    <th>图片</th>
                    <th>排序</th>
                    <th>状态</th>
                    <th>开始时间</th>
                    <th>结束时间</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="carousel in carouselList" :key="carousel.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleCarouselSelection(carousel.id)" :checked="selectedCarousels.includes(carousel.id)">
                    </td>
                    <td>{{ carousel.id }}</td>
                    <td>{{ carousel.title }}</td>
                    <td>
                      <div class="table-avatar">
                        <img :src="carousel.imageUrl" alt="轮播图" class="avatar-img" @click="previewImage(carousel.imageUrl)">
                      </div>
                    </td>
                    <td>{{ carousel.sortOrder }}</td>
                    <td>
                      <span :class="['status-badge', carousel.status === 1 ? 'status-active' : 'status-inactive']">
                        {{ carousel.status === 1 ? '启用' : '禁用' }}
                      </span>
                    </td>
                    <td>{{ formatDateTime(carousel.startTime) }}</td>
                    <td>{{ formatDateTime(carousel.endTime) }}</td>
                    <td>{{ formatDateTime(carousel.createTime) }}</td>
                    <td>{{ formatDateTime(carousel.updateTime) }}</td>
                    <td class="action-column">
                      <button @click="openEditCarouselModal(carousel)" class="edit-btn">
                        <span class="btn-icon"><img src="/bianji.png" alt="编辑" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="toggleCarouselStatus(carousel)" class="status-btn">
                        <span class="btn-icon"><img :src="carousel.status === 1 ? '/jinyong.png' : '/qiyong.png'" :alt="carousel.status === 1 ? '禁用' : '启用'" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleDeleteCarousel(carousel.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <div v-if="carouselList.length === 0" class="no-data">
                <p>暂无轮播图数据</p>
              </div>
              
              <div v-if="carouselList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  共 {{ totalCarousels }} 条记录，第 {{ carouselCurrentPage }} 页
                </div>
                <div class="pagination-controls">
                  <button @click="carouselPrevPage" :disabled="carouselCurrentPage === 1" class="page-btn">上一页</button>
                  <button @click="carouselNextPage" :disabled="carouselCurrentPage * carouselPageSize >= totalCarousels" class="page-btn">下一页</button>
                </div>
              </div>
            </div>
            
            <!-- 新增/编辑轮播图弹窗 -->
            <div v-if="showCarouselModal" class="modal-overlay">
              <div class="modal-content">
                <div class="modal-header">
                  <h3>{{ isEditCarousel ? '编辑轮播图' : '新增轮播图' }}</h3>
                  <button @click="showCarouselModal = false" class="close-btn">×</button>
                </div>
                <div class="modal-body">
                  <div class="form-group">
                    <label for="carouselTitle" class="required">标题</label>
                    <input type="text" id="carouselTitle" v-model="formCarousel.title" class="form-input" placeholder="请输入标题">
                  </div>
                  <div class="form-group">
                    <label for="carouselImageUrl" class="required">图片</label>
                    <div class="image-upload-section">
                      <div class="image-preview-container">
                        <img v-if="formCarousel.imageUrl" :src="formCarousel.imageUrl" alt="轮播图预览" class="image-preview">
                        <div v-else class="image-placeholder">
                          <span>暂无图片</span>
                        </div>
                      </div>
                      <div class="image-upload-actions">
                        <input type="file" id="carouselImageUpload" accept="image/*" @change="handleCarouselImageUpload" style="display: none;">
                        <label for="carouselImageUpload" class="upload-btn">选择图片</label>
                        <button v-if="formCarousel.imageUrl" @click="formCarousel.imageUrl = ''" class="remove-btn">移除图片</button>
                      </div>
                    </div>
                  </div>
                  <div class="form-group">
                    <label for="carouselSortOrder">排序</label>
                    <input type="number" id="carouselSortOrder" v-model="formCarousel.sortOrder" class="form-input" placeholder="请输入排序号">
                  </div>
                  <div class="form-group">
                    <label for="carouselStatus">状态</label>
                    <select id="carouselStatus" v-model="formCarousel.status" class="form-input">
                      <option :value="1">启用</option>
                      <option :value="0">禁用</option>
                    </select>
                  </div>
                  <div class="form-group">
                    <label for="carouselStartTime">开始时间</label>
                    <input type="datetime-local" id="carouselStartTime" v-model="formCarousel.startTime" class="form-input">
                  </div>
                  <div class="form-group">
                    <label for="carouselEndTime">结束时间</label>
                    <input type="datetime-local" id="carouselEndTime" v-model="formCarousel.endTime" class="form-input">
                  </div>
                </div>
                <div class="modal-footer">
                  <button @click="showCarouselModal = false" class="cancel-btn">取消</button>
                  <button @click="handleCarouselSave" class="save-btn">保存</button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'admin-info'" class="admin-list-content">
            
            
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="searchType" class="search-select">
                  <option value="username">用户名</option>
                  <option value="realName">真实姓名</option>
                </select>
                <input 
                  type="text" 
                  v-model="searchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleSearch"
                >
                <button @click="handleSearch" class="search-btn">搜索</button>
                <button @click="handleReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="loading" class="loading-indicator">
              <p>正在加载管理员列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="errorMessage" class="error-message">
              {{ errorMessage }}
            </div>
            
            <!-- 管理员列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleSelectAll($event)" :checked="selectedAdmins.length === adminList.length && adminList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>头像</th>
                    <th>真实姓名</th>
                    <th>角色</th>
                    <th>最后登录时间</th>
                    <th>状态</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="admin in adminList" :key="admin.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleAdminSelection(admin.id)" :checked="selectedAdmins.includes(admin.id)">
                    </td>
                    <td>{{ admin.id }}</td>
                    <td>{{ admin.username }}</td>
                    <td>
                      <div class="table-avatar">
                        <img :src="admin.avatar || '/glytouxiang.png'" alt="头像" class="avatar-img" @click="previewImage(admin.avatar || '/glytouxiang.png')">
                      </div>
                    </td>
                    <td>{{ admin.realName }}</td>
                    <td>{{ admin.role }}</td>
                    <td>{{ formatDateTime(admin.lastLoginTime) }}</td>
                    <td>{{ admin.status === 1 ? '启用' : '禁用' }}</td>
                    <td>{{ formatDateTime(admin.createTime) }}</td>
                    <td>{{ formatDateTime(admin.updateTime) }}</td>
                    <td class="action-column">
                      <button @click="handleResetPassword(admin.id)" class="edit-btn">
                        <span class="btn-icon"><img src="/czmm.png" alt="重置密码" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleDeleteAdmin(admin.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="adminList.length === 0" class="no-data">
                <p>暂无管理员数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="adminList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalAdmins }} 条记录，第 {{ currentPage }}/{{ Math.ceil(totalAdmins/pageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handlePageChange(1)" 
                    :disabled="currentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handlePageChange(currentPage - 1)" 
                    :disabled="currentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handlePageChange(currentPage + 1)" 
                    :disabled="currentPage === Math.ceil(totalAdmins/pageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handlePageChange(Math.ceil(totalAdmins/pageSize))" 
                    :disabled="currentPage === Math.ceil(totalAdmins/pageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'company-info'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="companySearchType" class="search-select">
                  <option value="companyName">企业名称</option>
                  <option value="username">用户名</option>
                  <option value="industry">行业</option>
                  <option value="financingStage">融资阶段</option>
                  <option value="status">启用状态</option>
                  <option value="auditStatus">审核状态</option>
                </select>
                <input 
                  type="text" 
                  v-model="companySearchKeyword" 
                  :placeholder="companySearchType === 'status' ? '启用/禁用' : companySearchType === 'auditStatus' ? '待审核/审核通过/审核不通过' : '请输入搜索关键词'" 
                  class="search-input"
                  @keyup.enter="handleCompanySearch"
                >
                <button @click="handleCompanySearch" class="search-btn">搜索</button>
                <button @click="handleCompanyReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleCompanyBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="companyLoading" class="loading-indicator">
              <p>正在加载企业列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="companyErrorMessage" class="error-message">
              {{ companyErrorMessage }}
            </div>
            
            <!-- 企业列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleCompanySelectAll($event)" :checked="selectedCompanies.length === companyList.length && companyList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>企业名称</th>
                    <th>用户名</th>
                    <th>企业logo</th>
                    <th>行业</th>
                    <th>规模</th>
                    <th>融资阶段</th>
                    <th>城市</th>
                    <th>状态</th>
                    <th>审核状态</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="company in companyList" :key="company.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleCompanySelection(company.id)" :checked="selectedCompanies.includes(company.id)">
                    </td>
                    <td>{{ company.id }}</td>
                    <td>{{ company.companyName }}</td>
                    <td>{{ company.username }}</td>
                    <td>
                      <div class="table-avatar">
                        <img :src="company.logo || '/gstouxiang.png'" alt="头像" class="avatar-img" @click="previewImage(company.logo || '/gstouxiang.png')">
                      </div>
                    </td>
                    <td>{{ company.industry }}</td>
                    <td>{{ company.scale }}</td>
                    <td>{{ company.financingStage }}</td>
                    <td>{{ company.city }}</td>
                    <td>{{ company.status === 1 ? '启用' : '禁用' }}</td>
                    <td><span :class="{'audit-status-pending': company.auditStatus === 0 || company.auditStatus === null, 'audit-status-approved': company.auditStatus === 1, 'audit-status-rejected': company.auditStatus === 2}">{{ company.auditStatus === 1 ? '审核通过' : company.auditStatus === 2 ? '审核不通过' : '待审核' }}</span></td>
                    <td>{{ formatDateTime(company.createTime) }}</td>
                    <td>{{ formatDateTime(company.updateTime) }}</td>
                    <td class="action-column">
                      <button @click="handleCompanyResetPassword(company.id)" class="edit-btn">
                        <span class="btn-icon"><img src="/czmm.png" alt="重置密码" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleCompanyUpdateStatus(company.id, company.status)" :class="company.status === 1 ? 'disable-btn' : 'enable-btn'">
                        <span class="btn-icon"><img :src="company.status === 1 ? '/jinyong.png' : '/qiyong.png'" alt="{{ company.status === 1 ? '禁用' : '启用' }}" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <!-- 审核操作下拉列表 -->
                      <div class="audit-operation">
                        <span class="btn-icon"><img src="/shenhe.png" alt="审核" style="width: 16px; height: 16px;" /></span>
                        <select 
                          v-model="company.selectedAuditStatus" 
                          @change="handleCompanyAuditSelect(company.id, company.selectedAuditStatus)"
                          class="audit-select"
                        >
                          <option value="" disabled selected>
                            {{ company.auditStatus === 0 || company.auditStatus === null ? '选择审核结果' : 
                               company.auditStatus === 1 ? '已通过' : '不合适' }}
                          </option>
                          <!-- 待审核状态可选择通过或拒绝 -->
                          <option v-if="company.auditStatus === 0 || company.auditStatus === null" value="1">审核通过</option>
                          <option v-if="company.auditStatus === 0 || company.auditStatus === null" value="2">审核不通过</option>
                          <!-- 审核通过状态可选择取消审核 -->
                          <option v-if="company.auditStatus === 1" value="0">取消审核</option>
                          <!-- 审核不通过状态可选择重新审核通过 -->
                          <option v-if="company.auditStatus === 2" value="1">重新审核通过</option>
                        </select>
                      </div>
                      <button @click="handleDeleteCompany(company.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="companyList.length === 0" class="no-data">
                <p>暂无企业数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="companyList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalCompanies }} 条记录，第 {{ companyCurrentPage }}/{{ Math.ceil(totalCompanies/companyPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleCompanyPageChange(1)" 
                    :disabled="companyCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleCompanyPageChange(companyCurrentPage - 1)" 
                    :disabled="companyCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleCompanyPageChange(companyCurrentPage + 1)" 
                    :disabled="companyCurrentPage === Math.ceil(totalCompanies/companyPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleCompanyPageChange(Math.ceil(totalCompanies/companyPageSize))" 
                    :disabled="companyCurrentPage === Math.ceil(totalCompanies/companyPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'company-modification-audit'" class="admin-list-content">
            <!-- 加载状态 -->
            <div v-if="modificationLoading" class="loading-indicator">
              <p>正在加载资质审核申请...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="modificationErrorMessage" class="error-message">
              {{ modificationErrorMessage }}
            </div>
            
            <!-- 资质审核申请列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>企业名称</th>
                    <th>行业</th>
                    <th>规模</th>
                    <th>融资阶段</th>
                    <th>城市</th>
                    <th>审核状态</th>
                    <th>创建时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="modification in modificationList" :key="modification.id">
                    <td>{{ modification.id }}</td>
                    <td>{{ modification.companyName }}</td>
                    <td>{{ modification.industry }}</td>
                    <td>{{ modification.scale }}</td>
                    <td>{{ modification.financingStage }}</td>
                    <td>{{ modification.city }}</td>
                    <td><span :class="{'audit-status-pending': modification.auditStatus === 0, 'audit-status-approved': modification.auditStatus === 1, 'audit-status-rejected': modification.auditStatus === 2}">{{ modification.auditStatus === 1 ? '审核通过' : modification.auditStatus === 2 ? '审核不通过' : '待审核' }}</span></td>
                    <td>{{ formatDateTime(modification.createTime) }}</td>
                    <td class="action-column">
                      <button @click="handleViewModification(modification.id)" class="edit-btn">查看</button>
                      <button v-if="modification.auditStatus === 0" @click="handleApproveModification(modification.id)" class="enable-btn">通过</button>
                      <button v-if="modification.auditStatus === 0" @click="handleRejectModification(modification.id)" class="disable-btn">拒绝</button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="modificationList.length === 0" class="no-data">
                <p>暂无资质审核申请</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="modificationList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalModifications }} 条记录，第 {{ modificationCurrentPage }}/{{ Math.ceil(totalModifications/modificationPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleModificationPageChange(1)" 
                    :disabled="modificationCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleModificationPageChange(modificationCurrentPage - 1)" 
                    :disabled="modificationCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleModificationPageChange(modificationCurrentPage + 1)" 
                    :disabled="modificationCurrentPage === Math.ceil(totalModifications/modificationPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleModificationPageChange(Math.ceil(totalModifications/modificationPageSize))" 
                    :disabled="modificationCurrentPage === Math.ceil(totalModifications/modificationPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'user-info'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="userSearchType" class="search-select">
                  <option value="username">用户名</option>
                  <option value="realName">真实姓名</option>
                  <option value="phone">手机号</option>
                  <option value="email">邮箱</option>
                  <option value="status">启用状态</option>
                </select>
                <input 
                  type="text" 
                  v-model="userSearchKeyword" 
                  :placeholder="userSearchType === 'status' ? '启用/禁用' : '请输入搜索关键词'" 
                  class="search-input"
                  @keyup.enter="handleUserSearch"
                >
                <button @click="handleUserSearch" class="search-btn">搜索</button>
                <button @click="handleUserReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleUserBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="userLoading" class="loading-indicator">
              <p>正在加载用户列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="userErrorMessage" class="error-message">
              {{ userErrorMessage }}
            </div>
            
            <!-- 用户列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleUserSelectAll($event)" :checked="selectedUsers.length === userList.length && userList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>用户名</th>
                    <th>真实姓名</th>
                    <th>头像</th>
                    <th>手机号</th>
                    <th>邮箱</th>
                    <th>注册时间</th>
                    <th>最后登录时间</th>
                    <th>状态</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="user in userList" :key="user.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleUserSelection(user.id)" :checked="selectedUsers.includes(user.id)">
                    </td>
                    <td>{{ user.id }}</td>
                    <td>{{ user.username }}</td>
                    <td>{{ user.realName }}</td>
                    <td>
                      <div class="table-avatar">
                        <img :src="user.avatar || '/yhtouxiang.png'" alt="头像" class="avatar-img" @click="previewImage(user.avatar || '/yhtouxiang.png')">
                      </div>
                    </td>
                    <td>{{ user.phone }}</td>
                    <td>{{ user.email }}</td>
                    <td>{{ formatDateTime(user.createTime) }}</td>
                    <td>{{ formatDateTime(user.lastLoginTime) }}</td>
                    <td>{{ user.status === 1 ? '启用' : '禁用' }}</td>
                    <td class="action-column">
                      <button @click="handleUserResetPassword(user.id)" class="edit-btn">
                        <span class="btn-icon"><img src="/czmm.png" alt="重置密码" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleUserUpdateStatus(user.id, user.status)" :class="user.status === 1 ? 'disable-btn' : 'enable-btn'">
                        <span class="btn-icon"><img :src="user.status === 1 ? '/jinyong.png' : '/qiyong.png'" alt="{{ user.status === 1 ? '禁用' : '启用' }}" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleDeleteUser(user.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="userList.length === 0" class="no-data">
                <p>暂无用户数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="userList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalUsers }} 条记录，第 {{ userCurrentPage }}/{{ Math.ceil(totalUsers/userPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleUserPageChange(1)" 
                    :disabled="userCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleUserPageChange(userCurrentPage - 1)" 
                    :disabled="userCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleUserPageChange(userCurrentPage + 1)" 
                    :disabled="userCurrentPage === Math.ceil(totalUsers/userPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleUserPageChange(Math.ceil(totalUsers/userPageSize))" 
                    :disabled="userCurrentPage === Math.ceil(totalUsers/userPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 日志管理内容 -->
          <div v-else-if="activeSubMenu === 'log-management'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="logSearchType" class="search-select">
                  <option value="action">操作类型</option>
                  <option value="operator">操作人</option>
                  <option value="ip">IP地址</option>
                  <option value="type">日志类型</option>
                </select>
                <input 
                  type="text" 
                  v-model="logSearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleLogSearch"
                >
                <button @click="handleLogSearch" class="search-btn">搜索</button>
                <button @click="handleLogReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button 
                  @click="handleLogBatchDelete" 
                  class="batch-delete-btn"
                  :disabled="selectedLogIds.length === 0"
                >
                  批量删除 ({{ selectedLogIds.length }})
                </button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="logLoading" class="loading-indicator">
              <p>正在加载日志列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="logErrorMessage" class="error-message">
              {{ logErrorMessage }}
            </div>
            
            <!-- 日志列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input 
                        type="checkbox" 
                        @change="toggleLogSelectAll($event)" 
                        :checked="isLogAllSelected"
                      >
                    </th>
                    <th>ID</th>
                    <th>操作类型</th>
                    <th>操作内容</th>
                    <th>操作人</th>
                    <th>IP地址</th>
                    <th>日志类型</th>
                    <th>操作时间</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="log in logList" :key="log.id">
                    <td class="checkbox-column">
                      <input 
                        type="checkbox" 
                        :value="log.id"
                        v-model="selectedLogIds"
                      >
                    </td>
                    <td>{{ log.id }}</td>
                    <td>{{ log.action }}</td>
                    <td>{{ log.content }}</td>
                    <td>{{ log.operator }}</td>
                    <td>{{ log.ip }}</td>
                    <td>{{ getLogTypeText(log.type) }}</td>
                    <td>{{ formatDateTime(log.createTime) }}</td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="logList.length === 0" class="no-data">
                <p>暂无日志数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="logList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalLogs }} 条记录，第 {{ logCurrentPage }}/{{ Math.ceil(totalLogs/logPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleLogPageChange(1)" 
                    :disabled="logCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleLogPageChange(logCurrentPage - 1)" 
                    :disabled="logCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleLogPageChange(logCurrentPage + 1)" 
                    :disabled="logCurrentPage === Math.ceil(totalLogs/logPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleLogPageChange(Math.ceil(totalLogs/logPageSize))" 
                    :disabled="logCurrentPage === Math.ceil(totalLogs/logPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 意见反馈管理 -->
          <div v-else-if="activeSubMenu === 'feedback-management'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="feedbackSearchType" class="search-select">
                  <option value="type">反馈类型</option>
                  <option value="status">状态</option>
                </select>
                <select v-model="feedbackSearchKeyword" class="search-input" :disabled="!feedbackSearchType">
                  <option value="">请选择</option>
                  <!-- 反馈类型选项 -->
                  <option v-if="feedbackSearchType === 'type'" value="technical">技术问题</option>
                  <option v-if="feedbackSearchType === 'type'" value="optimization">优化建议</option>
                  <option v-if="feedbackSearchType === 'type'" value="bug">Bug报告</option>
                  <option v-if="feedbackSearchType === 'type'" value="other">其他</option>
                  <!-- 状态选项 -->
                  <option v-if="feedbackSearchType === 'status'" value="0">待处理</option>
                  <option v-if="feedbackSearchType === 'status'" value="1">处理中</option>
                  <option v-if="feedbackSearchType === 'status'" value="2">已完成</option>
                </select>
                <button @click="handleFeedbackSearch" class="search-btn">搜索</button>
                <button @click="handleFeedbackReset" class="reset-btn">重置</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="feedbackLoading" class="loading-indicator">
              <p>正在加载反馈列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="feedbackErrorMessage" class="error-message">
              {{ feedbackErrorMessage }}
            </div>
            
            <!-- 反馈列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>求职者ID</th>
                    <th>反馈类型</th>
                    <th>反馈内容</th>
                    <th>联系方式</th>
                    <th>状态</th>
                    <th>是否已读</th>
                    <th>创建时间</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="feedback in feedbackList" :key="feedback.id">
                    <td>{{ feedback.id }}</td>
                    <td>{{ feedback.seekerId }}</td>
                    <td>{{ getFeedbackTypeText(feedback.type) }}</td>
                    <td class="content-cell">{{ feedback.content }}</td>
                    <td>{{ feedback.contact || '-' }}</td>
                    <td>{{ getFeedbackStatusText(feedback.status) }}</td>
                    <td>{{ feedback.isRead === 1 ? '已读' : '未读' }}</td>
                    <td>{{ formatDateTime(feedback.createTime) }}</td>
                    <td>
                      <button 
                        @click="handleFeedbackReply(feedback)" 
                        class="action-btn reply-btn"
                        :disabled="feedback.status === 2"
                      >
                        {{ feedback.status === 2 ? '已回复' : '回复' }}
                      </button>
                      <template v-if="feedback.status === 2">
                        <span class="status-tag completed">已完成</span>
                      </template>
                      <select 
                        v-else 
                        @change="handleFeedbackStatusChange($event, feedback.id, feedback.status)" 
                        class="status-select"
                      >
                        <option v-if="feedback.status === 0" value="0" selected>待处理</option>
                        <option v-if="feedback.status === 1" value="1" selected>处理中</option>
                        <option v-if="feedback.status === 0" value="1">处理中</option>
                        <option v-if="feedback.status === 0 || feedback.status === 1" value="2">已完成</option>
                      </select>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="feedbackList.length === 0" class="no-data">
                <p>暂无反馈数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalFeedbacks }} 条记录，第 {{ feedbackCurrentPage }}/{{ Math.ceil(totalFeedbacks/feedbackPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleFeedbackPageChange(1)" 
                    :disabled="feedbackCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleFeedbackPageChange(feedbackCurrentPage - 1)" 
                    :disabled="feedbackCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleFeedbackPageChange(feedbackCurrentPage + 1)" 
                    :disabled="feedbackCurrentPage === Math.ceil(totalFeedbacks/feedbackPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleFeedbackPageChange(Math.ceil(totalFeedbacks/feedbackPageSize))" 
                    :disabled="feedbackCurrentPage === Math.ceil(totalFeedbacks/feedbackPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 意见反馈回复弹窗 -->
          <div v-if="showFeedbackReplyModal" class="modal-overlay" @click.self="closeFeedbackReplyModal">
            <div class="feedback-reply-modal">
              <div class="modal-header">
                <h3>回复意见反馈</h3>
                <button class="close-btn" @click="closeFeedbackReplyModal">&times;</button>
              </div>
              <div class="modal-body">
                <div class="feedback-detail">
                  <div class="detail-item">
                    <span class="label">求职者ID：</span>
                    <span>{{ currentFeedback?.seekerId }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">反馈类型：</span>
                    <span>{{ getFeedbackTypeText(currentFeedback?.type) }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">反馈内容：</span>
                    <p>{{ currentFeedback?.content }}</p>
                  </div>
                  <div class="detail-item" v-if="currentFeedback?.replyContent">
                    <span class="label">当前回复：</span>
                    <p>{{ currentFeedback?.replyContent }}</p>
                  </div>
                </div>
                <div class="form-group">
                  <label for="replyContent" class="required">回复内容</label>
                  <textarea id="replyContent" v-model="replyContent" class="form-textarea" rows="4"></textarea>
                  <div v-if="replyError" class="error-message">{{ replyError }}</div>
                </div>
                <div class="form-actions">
                  <button @click="submitFeedbackReply" class="submit-btn">提交回复</button>
                  <button @click="closeFeedbackReplyModal" class="cancel-btn">取消</button>
                </div>
              </div>
            </div>
          </div>
          
          <div v-else-if="activeSubMenu === 'industry-info'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="industrySearchType" class="search-select">
                  <option value="industryName">行业名称</option>
                </select>
                <input 
                  type="text" 
                  v-model="industrySearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleIndustrySearch"
                >
                <button @click="handleIndustrySearch" class="search-btn">搜索</button>
                <button @click="handleIndustryReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleIndustryAdd" class="add-btn">新增</button>
                <button @click="handleIndustryBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="industryLoading" class="loading-indicator">
              <p>正在加载行业信息列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="industryErrorMessage" class="error-message">
              {{ industryErrorMessage }}
            </div>
            
            <!-- 行业信息列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleIndustrySelectAll($event)" :checked="selectedIndustries.length === industryList.length && industryList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>行业名称</th>
                    <th>行业描述</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="industry in industryList" :key="industry.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleIndustrySelection(industry.id)" :checked="selectedIndustries.includes(industry.id)">
                    </td>
                    <td>{{ industry.id }}</td>
                    <td>{{ industry.industryName }}</td>
                    <td>{{ industry.industryDesc || '-' }}</td>
                    <td>{{ formatDateTime(industry.createTime) }}</td>
                    <td>{{ formatDateTime(industry.updateTime) }}</td>
                    <td class="action-column">
                      <button @click="handleIndustryEdit(industry)" class="edit-btn">
                        <span class="btn-icon"><img src="/bianji.png" alt="编辑" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleDeleteIndustry(industry.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="industryList.length === 0" class="no-data">
                <p>暂无行业信息数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="industryList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalIndustries }} 条记录，第 {{ industryCurrentPage }}/{{ Math.ceil(totalIndustries/industryPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleIndustryPageChange(1)" 
                    :disabled="industryCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleIndustryPageChange(industryCurrentPage - 1)" 
                    :disabled="industryCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleIndustryPageChange(industryCurrentPage + 1)" 
                    :disabled="industryCurrentPage === Math.ceil(totalIndustries/industryPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleIndustryPageChange(Math.ceil(totalIndustries/industryPageSize))" 
                    :disabled="industryCurrentPage === Math.ceil(totalIndustries/industryPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
            
            <!-- 新增/编辑行业信息弹窗 -->
            <div v-if="showIndustryModal" class="modal-overlay">
              <div class="modal-content">
                <div class="modal-header">
                  <h3>{{ isEditIndustry ? '编辑行业信息' : '新增行业信息' }}</h3>
                  <button @click="showIndustryModal = false" class="close-btn">×</button>
                </div>
                <div class="modal-body">
                  <div class="form-group">
                    <label for="industryName" class="required">行业名称</label>
                    <input type="text" id="industryName" v-model="formIndustry.industryName" class="form-input" placeholder="请输入行业名称">
                  </div>
                  <div class="form-group">
                    <label for="industryDesc">行业描述</label>
                    <textarea id="industryDesc" v-model="formIndustry.industryDesc" class="form-textarea" rows="4" placeholder="请输入行业描述"></textarea>
                  </div>
                </div>
                <div class="modal-footer">
                  <button @click="showIndustryModal = false" class="cancel-btn">取消</button>
                  <button @click="handleIndustrySave" class="save-btn">保存</button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'job-info'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="jobSearchType" class="search-select">
                  <option value="title">职位名称</option>
                  <option value="companyName">企业名称</option>
                  <option value="category">职位类别</option>
                  <option value="workCity">工作城市</option>
                  <option value="status">审核状态</option>
                </select>
                <input 
                  type="text" 
                  v-model="jobSearchKeyword" 
                  :placeholder="jobSearchType === 'status' ? '待审核/审核通过/审核不通过' : '请输入搜索关键词'" 
                  class="search-input"
                  @keyup.enter="handleJobSearch"
                >
                <button @click="handleJobSearch" class="search-btn">搜索</button>
                <button @click="handleJobReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleJobBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="jobLoading" class="loading-indicator">
              <p>正在加载职位列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="jobErrorMessage" class="error-message">
              {{ jobErrorMessage }}
            </div>
            
            <!-- 职位列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleJobSelectAll($event)" :checked="selectedJobs.length === jobList.length && jobList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>职位名称</th>
                    <th>企业名称</th>
                    <th>职位类别</th>
                    <th>工作城市</th>
                    <th>薪资范围</th>
                    <th>工作类型</th>
                    <th>学历要求</th>
                    <th>审核状态</th>
                    <th>创建时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="job in jobList" :key="job.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleJobSelection(job.id)" :checked="selectedJobs.includes(job.id)">
                    </td>
                    <td>{{ job.id }}</td>
                    <td>{{ job.title }}</td>
                    <td>{{ job.companyName }}</td>
                    <td>{{ job.category }}</td>
                    <td>{{ job.workCity }}</td>
                    <td>{{ job.salaryMin }}-{{ job.salaryMax }}{{ job.salaryUnit }}</td>
                    <td>{{ job.workType }}</td>
                    <td>{{ job.educationRequired }}</td>
                    <td><span :class="{'audit-status-pending': job.status === 0, 'audit-status-approved': job.status === 1, 'audit-status-rejected': job.status === 2}">{{ job.status === 1 ? '审核通过' : job.status === 2 ? '审核不通过' : '待审核' }}</span></td>
                    <td>{{ formatDateTime(job.createTime) }}</td>
                    <td class="action-column">
                      <!-- 审核操作下拉列表 -->
                      <div class="audit-operation">
                        <span class="btn-icon"><img src="/shenhe.png" alt="审核" style="width: 16px; height: 16px;" /></span>
                        <select 
                          v-model="job.selectedStatus" 
                          @change="handleJobAuditSelect(job.id, job.selectedStatus)"
                          class="audit-select"
                        >
                          <option value="" disabled selected>
                            {{ job.status === 0 ? '选择审核结果' : 
                               job.status === 1 ? '已通过' : '不合适' }}
                          </option>
                          <!-- 待审核状态可选择通过或拒绝 -->
                          <option v-if="job.status === 0" value="1">审核通过</option>
                          <option v-if="job.status === 0" value="2">审核不通过</option>
                          <!-- 审核通过状态可选择取消审核 -->
                          <option v-if="job.status === 1" value="0">取消审核</option>
                          <!-- 审核不通过状态可选择重新审核通过 -->
                          <option v-if="job.status === 2" value="1">重新审核通过</option>
                        </select>
                      </div>
                      <button @click="handleDeleteJob(job.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="jobList.length === 0" class="no-data">
                <p>暂无职位数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="jobList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalJobs }} 条记录，第 {{ jobCurrentPage }}/{{ Math.ceil(totalJobs/jobPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleJobPageChange(1)" 
                    :disabled="jobCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleJobPageChange(jobCurrentPage - 1)" 
                    :disabled="jobCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleJobPageChange(jobCurrentPage + 1)" 
                    :disabled="jobCurrentPage === Math.ceil(totalJobs/jobPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleJobPageChange(Math.ceil(totalJobs/jobPageSize))" 
                    :disabled="jobCurrentPage === Math.ceil(totalJobs/jobPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'job-application'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="deliverySearchType" class="search-select">
                  <option value="companyName">企业名称</option>
                  <option value="jobTitle">岗位名称</option>
                  <option value="jobSeekerName">投递者姓名</option>
                </select>
                <input 
                  type="text" 
                  v-model="deliverySearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleDeliverySearch"
                >
                <button @click="handleDeliverySearch" class="search-btn">搜索</button>
                <button @click="handleDeliveryReset" class="reset-btn">重置</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="deliveryLoading" class="loading-indicator">
              <p>正在加载投递记录...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="deliveryErrorMessage" class="error-message">
              {{ deliveryErrorMessage }}
            </div>
            
            <!-- 投递记录列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>企业名称</th>
                    <th>岗位名称</th>
                    <th>姓名</th>
                    <th>简历</th>
                    <th>投递状态</th>
                    <th>投递时间</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="delivery in deliveryList" :key="delivery.id">
                    <td>{{ delivery.id }}</td>
                    <td>
                      <span 
                        v-if="delivery.companyId && delivery.companyName"
                        class="link-text"
                        @click="goToCompanyDetail(delivery.companyId)"
                      >
                        {{ delivery.companyName }}
                      </span>
                      <span v-else>-</span>
                    </td>
                    <td>
                      <span 
                        v-if="delivery.positionId && delivery.jobTitle"
                        class="link-text"
                        @click="goToJobDetail(delivery.positionId)"
                      >
                        {{ delivery.jobTitle }}
                      </span>
                      <span v-else>-</span>
                    </td>
                    <td>{{ delivery.jobSeekerName || '-' }}</td>
                    <td>
                      <span 
                        v-if="delivery.resume" 
                        class="resume-link" 
                        @click="previewResume(delivery)"
                      >
                        查看简历
                      </span>
                      <span v-else>-</span>
                    </td>
                    <td>{{ formatDeliveryStatus(delivery.status) }}</td>
                    <td>{{ formatDateTime(delivery.deliveryTime) }}</td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="deliveryList.length === 0" class="no-data">
                <p>暂无投递记录</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="deliveryList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalDeliveries }} 条记录，第 {{ deliveryCurrentPage }}/{{ Math.ceil(totalDeliveries/deliveryPageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleDeliveryPageChange(1)" 
                    :disabled="deliveryCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleDeliveryPageChange(deliveryCurrentPage - 1)" 
                    :disabled="deliveryCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleDeliveryPageChange(deliveryCurrentPage + 1)" 
                    :disabled="deliveryCurrentPage === Math.ceil(totalDeliveries/deliveryPageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleDeliveryPageChange(Math.ceil(totalDeliveries/deliveryPageSize))" 
                    :disabled="deliveryCurrentPage === Math.ceil(totalDeliveries/deliveryPageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div v-else-if="activeSubMenu === 'system-notice'" class="admin-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="noticeSearchType" class="search-select">
                  <option value="title">标题</option>
                </select>
                <input 
                  type="text" 
                  v-model="noticeSearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleNoticeSearch"
                >
                <button @click="handleNoticeSearch" class="search-btn">搜索</button>
                <button @click="handleNoticeReset" class="reset-btn">重置</button>
              </div>
              <div class="action-buttons">
                <button @click="handleNoticeAdd" class="add-btn">新增</button>
                <button @click="handleNoticeBatchDelete" class="batch-delete-btn">批量删除</button>
              </div>
            </div>
            
            <!-- 加载状态 -->
            <div v-if="noticeLoading" class="loading-indicator">
              <p>正在加载公告列表...</p>
            </div>
            
            <!-- 错误信息 -->
            <div v-else-if="noticeErrorMessage" class="error-message">
              {{ noticeErrorMessage }}
            </div>
            
            <!-- 公告列表表格 -->
            <div v-else class="admin-list-table-container">
              <table class="admin-list-table">
                <thead>
                  <tr>
                    <th class="checkbox-column">
                      <input type="checkbox" @change="toggleNoticeSelectAll($event)" :checked="selectedNotices.length === noticeList.length && noticeList.length > 0">
                    </th>
                    <th>ID</th>
                    <th>标题</th>
                    <th>内容</th>
                    <th>发布时间</th>
                    <th>创建时间</th>
                    <th>更新时间</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="notice in noticeList" :key="notice.id">
                    <td class="checkbox-column">
                      <input type="checkbox" @change="toggleNoticeSelection(notice.id)" :checked="selectedNotices.includes(notice.id)">
                    </td>
                    <td>{{ notice.id }}</td>
                    <td>{{ notice.title }}</td>
                    <td>{{ stripHtmlTags(notice.content) }}</td>
                    <td>{{ formatDateTime(notice.publishTime) }}</td>
                    <td>{{ formatDateTime(notice.createTime) }}</td>
                    <td>{{ formatDateTime(notice.updateTime) }}</td>
                    <td class="action-column">
                      <button @click="handleNoticeEdit(notice)" class="edit-btn">
                        <span class="btn-icon"><img src="/bianji.png" alt="编辑" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleDeleteNotice(notice.id)" class="delete-btn">
                        <span class="btn-icon"><img src="/del.png" alt="删除" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleToggleStatus(notice)" :class="notice.status === 1 ? 'unpublish-btn' : 'publish-btn'">
                        <span class="btn-icon"><img :src="notice.status === 1 ? '/xiajia.png' : '/fabu.png'" :alt="notice.status === 1 ? '下架' : '发布'" style="width: 16px; height: 16px;" /></span>
                      </button>
                    </td>
                  </tr>
                </tbody>
              </table>
              
              <!-- 无数据提示 -->
              <div v-if="noticeList.length === 0" class="no-data">
                <p>暂无公告数据</p>
              </div>
              
              <!-- 分页区域 -->
              <div v-if="noticeList.length > 0" class="pagination-section">
                <div class="pagination-info">
                  <span>共 {{ totalNotices }} 条记录，第 {{ noticeCurrentPage }}/{{ Math.ceil(totalNotices/noticePageSize) }} 页</span>
                </div>
                <div class="pagination-controls">
                  <button 
                    @click="handleNoticePageChange(1)" 
                    :disabled="noticeCurrentPage === 1"
                    class="page-btn"
                  >
                    首页
                  </button>
                  <button 
                    @click="handleNoticePageChange(noticeCurrentPage - 1)" 
                    :disabled="noticeCurrentPage === 1"
                    class="page-btn"
                  >
                    上一页
                  </button>
                  <button 
                    @click="handleNoticePageChange(noticeCurrentPage + 1)" 
                    :disabled="noticeCurrentPage === Math.ceil(totalNotices/noticePageSize)"
                    class="page-btn"
                  >
                    下一页
                  </button>
                  <button 
                    @click="handleNoticePageChange(Math.ceil(totalNotices/noticePageSize))" 
                    :disabled="noticeCurrentPage === Math.ceil(totalNotices/noticePageSize)"
                    class="page-btn"
                  >
                    末页
                  </button>
                </div>
              </div>
            </div>
            
            <!-- 新增/编辑公告弹窗 -->
            <div v-if="showNoticeModal" class="modal-overlay">
              <div class="modal-content">
                <div class="modal-header">
                  <h3>{{ isEditNotice ? '编辑公告' : '新增公告' }}</h3>
                  <button @click="showNoticeModal = false" class="close-btn">×</button>
                </div>
                <div class="modal-body">
                  <div class="form-group">
                    <label for="noticeTitle">标题</label>
                    <input type="text" id="noticeTitle" v-model="formNotice.title" class="form-input">
                  </div>
                  <div class="form-group">
                    <label for="noticeContent">内容</label>
                    <QuillEditor 
                      :content="formNotice.content" 
                      :options="quillOptions"
                      class="rich-text-editor"
                      @update:content="updateNoticeContent"
                    />
                  </div>
                  <div class="form-group">
                    <label for="noticePublishTime">发布时间</label>
                    <input type="datetime-local" id="noticePublishTime" v-model="formNotice.publishTime" class="form-input">
                  </div>
                </div>
                <div class="modal-footer">
                  <button @click="showNoticeModal = false" class="cancel-btn">取消</button>
                  <button @click="handleNoticeSave" class="save-btn">保存</button>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 简历预览模态框 -->
        <div v-if="showResumeModal" class="modal-overlay" @click="closeResumeModal">
          <div class="modal-content" @click.stop>
            <div class="modal-header">
              <h3>简历预览</h3>
              <button class="close-button" @click="closeResumeModal">×</button>
            </div>
            <div class="modal-body" v-if="currentResume">
              <div class="resume-content-wrapper">
                <div class="basic-info-section">
                  <div class="photo-section">
                    <div v-if="currentResume.photoPath" class="photo-display">
                      <img :src="currentResume.photoPath" alt="证件照" class="resume-photo" />
                    </div>
                    <div v-else class="photo-placeholder">
                      <span class="placeholder-icon">👤</span>
                    </div>
                  </div>
                  <div class="info-section">
                    <div class="info-name">{{ currentResume.name || '未填写' }}</div>
                    <div class="info-summary">
                      <span v-if="currentResume.gender">{{ currentResume.gender }}</span>
                      <span v-if="currentResume.gender && currentResume.education"> | </span>
                      <span v-if="currentResume.education">{{ currentResume.education }}</span>
                      <span v-if="currentResume.education && currentResume.workExperienceYears"> | </span>
                      <span v-if="currentResume.workExperienceYears">{{ currentResume.workExperienceYears }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">电话：</span>
                      <span class="info-value">{{ currentResume.phone || '未填写' }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">邮箱：</span>
                      <span class="info-value">{{ currentResume.email || '未填写' }}</span>
                    </div>
                    <div class="info-item">
                      <span class="info-label">期望薪资：</span>
                      <span class="info-value">{{ formatResumeSalary(currentResume) }}</span>
                    </div>
                  </div>
                </div>

                <div v-if="currentResume.schoolName || currentResume.majorName || currentResume.educationLevel" class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">教育经历：</div>
                  <div class="section-content">
                    <div class="section-row">
                      <span class="section-time">{{ currentResume.enrollmentDate || '未填写' }} ~ {{ currentResume.graduationDate || '未填写' }}</span>
                      <span class="section-highlight">{{ currentResume.schoolName || '未填写' }}</span>
                      <span class="section-highlight">{{ currentResume.majorName }}（{{ currentResume.educationLevel }}）</span>
                    </div>
                    <div v-if="currentResume.majorCourses" class="section-description">
                      主修课程：{{ currentResume.majorCourses }}
                    </div>
                  </div>
                </div>

                <div v-if="currentResume.workCompanyName || currentResume.workPositionName" class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">工作经历：</div>
                  <div class="section-content">
                    <div class="section-row">
                      <span class="section-time">{{ currentResume.workEntryDate || '未填写' }} ~ {{ currentResume.workDepartureDate || '未填写' }}</span>
                      <span class="section-highlight">{{ currentResume.workCompanyName || '未填写' }}</span>
                      <span class="section-highlight">{{ currentResume.workPositionName }}</span>
                    </div>
                    <div v-if="currentResume.workDescription" class="section-description">
                      {{ currentResume.workDescription }}
                    </div>
                  </div>
                </div>

                <div v-if="currentResume.projectName" class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">项目经验：</div>
                  <div class="section-content">
                    <div class="section-row project-row">
                      <span class="section-time">{{ currentResume.projectStartDate || '未填写' }} ~ {{ currentResume.projectEndDate || '未填写' }}</span>
                      <span class="section-highlight project-name">{{ currentResume.projectName || '未填写' }}</span>
                    </div>
                    <div v-if="currentResume.projectDescription" class="section-description">
                      项目介绍：{{ currentResume.projectDescription }}
                    </div>
                    <div v-if="currentResume.myResponsibilities" class="section-description">
                      我的职责：{{ currentResume.myResponsibilities }}
                    </div>
                    <div v-if="currentResume.projectAchievements" class="section-description">
                      项目成果：{{ currentResume.projectAchievements }}
                    </div>
                  </div>
                </div>

                <div v-if="currentResume.skills" class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">技能：</div>
                  <div class="section-content">
                    <div class="section-description">
                      {{ currentResume.skills }}
                    </div>
                  </div>
                </div>

                <div v-if="currentResume.selfEvaluation" class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">自我评价：</div>
                  <div class="section-content">
                    <div class="section-description">
                      {{ currentResume.selfEvaluation }}
                    </div>
                  </div>
                </div>

                <div class="resume-section">
                  <div class="section-header-bar"></div>
                  <div class="section-title">附件简历：</div>
                  <div class="section-content">
                    <div v-if="currentResume.attachmentPath" class="attachment-link" @click="openAttachment(currentResume.attachmentPath)">
                      <span class="attachment-icon">📄</span>
                      <span class="attachment-text">{{ getResumeFileName(currentResume.attachmentPath) }}</span>
                    </div>
                    <div v-else class="attachment-empty">
                      暂无附件简历
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn-secondary" @click="closeResumeModal">关闭</button>
            </div>
          </div>
        </div>

        <!-- 企业详情模态框 -->
        <div v-if="showCompanyModal" class="modal-overlay" @click="closeCompanyModal">
          <div class="modal-content company-modal" @click.stop>
            <div class="modal-header">
              <h3>企业详情</h3>
              <button class="close-button" @click="closeCompanyModal">×</button>
            </div>
            <div class="modal-body">
              <div v-if="companyDetailLoading" class="loading-indicator">
                <p>正在加载企业详情...</p>
              </div>
              <div v-else-if="currentCompany" class="company-detail-content">
                <div class="company-header">
                  <div class="company-logo">
                    <img :src="currentCompany.logo || '/gstouxiang.png'" alt="公司Logo" class="logo-img">
                  </div>
                  <div class="company-info">
                    <div class="company-name">{{ currentCompany.companyName }}</div>
                    <div class="company-status">状态：{{ currentCompany.status === 1 ? '正常' : '异常' }}</div>
                  </div>
                </div>
                <div class="company-details">
                  <div class="detail-item">
                    <span class="detail-label">行业：</span>
                    <span class="detail-value">{{ currentCompany.industry || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">规模：</span>
                    <span class="detail-value">{{ currentCompany.scale || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">融资阶段：</span>
                    <span class="detail-value">{{ currentCompany.financingStage || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">城市：</span>
                    <span class="detail-value">{{ currentCompany.city || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">地址：</span>
                    <span class="detail-value">{{ currentCompany.address || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">联系电话：</span>
                    <span class="detail-value">{{ currentCompany.contactPhone || '暂无' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="detail-label">联系邮箱：</span>
                    <span class="detail-value">{{ currentCompany.contactEmail || '暂无' }}</span>
                  </div>
                </div>
                <div class="company-description">
                  <h3 class="block-title">企业介绍</h3>
                  <p class="block-text">{{ currentCompany.description || '暂无企业介绍' }}</p>
                </div>
              </div>
              <div v-else class="no-data">
                <p>暂无企业信息</p>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn-secondary" @click="closeCompanyModal">关闭</button>
            </div>
          </div>
        </div>

        <!-- 岗位详情模态框 -->
        <div v-if="showJobModal" class="modal-overlay" @click="closeJobModal">
          <div class="modal-content job-modal" @click.stop>
            <div class="modal-header">
              <h3>岗位详情</h3>
              <button class="close-button" @click="closeJobModal">×</button>
            </div>
            <div class="modal-body">
              <div v-if="jobDetailLoading" class="loading-indicator">
                <p>正在加载岗位详情...</p>
              </div>
              <div v-else-if="currentJob" class="job-detail-content">
                <div class="job-header">
                  <div class="job-title">{{ currentJob.title }}</div>
                  <div class="job-salary">{{ formatJobSalary(currentJob.salaryMin, currentJob.salaryMax, currentJob.salaryUnit) }}</div>
                </div>
                <div class="job-basic-info">
                  <span>{{ currentJob.workCity }}</span>
                  <span>/</span>
                  <span>{{ formatJobExperience(currentJob.experienceRequired) }}</span>
                  <span>/</span>
                  <span>{{ currentJob.educationRequired }}</span>
                  <span>/</span>
                  <span>{{ currentJob.workType }}</span>
                </div>
                <div class="job-description">
                  <h3 class="block-title">岗位职责</h3>
                  <p class="block-text">{{ currentJob.description || '暂无岗位职责' }}</p>
                </div>
                <div class="job-requirements">
                  <h3 class="block-title">岗位要求</h3>
                  <p class="block-text">{{ currentJob.requirements || '暂无岗位要求' }}</p>
                </div>
                <div class="job-company-info">
                  <h3 class="block-title">公司信息</h3>
                  <div class="company-item">
                    <span class="detail-label">公司名称：</span>
                    <span class="detail-value">{{ currentJob.companyName || '暂无' }}</span>
                  </div>
                  <div class="company-item">
                    <span class="detail-label">行业：</span>
                    <span class="detail-value">{{ currentJob.industry || '暂无' }}</span>
                  </div>
                  <div class="company-item">
                    <span class="detail-label">公司规模：</span>
                    <span class="detail-value">{{ currentJob.companySize || '暂无' }}</span>
                  </div>
                  <div class="company-item">
                    <span class="detail-label">公司地址：</span>
                    <span class="detail-value">{{ currentJob.companyAddress || '暂无' }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="no-data">
                <p>暂无岗位信息</p>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn-secondary" @click="closeJobModal">关闭</button>
            </div>
          </div>
        </div>
        
        <!-- 图片预览弹窗 -->
        <div v-if="showImagePreview" class="image-preview-overlay" @click="closeImagePreview">
          <div class="image-preview-content" @click.stop>
            <img :src="previewImageUrl" alt="图片预览" class="preview-image">
          </div>
        </div>
        
        <!-- 管理员页脚 -->
        <AdminFooter />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AdminFooter from './AdminFooter.vue'
import { QuillEditor } from 'vue-quill-next'
import 'quill/dist/quill.snow.css'
import * as echarts from 'echarts'

const router = useRouter()

// 控制下拉菜单显示状态
const showDropdown = ref(false)
const activeMenu = ref('home')
const activeSubMenu = ref('')
const expandedMenus = ref({
  user: false,
  system: false,
  info: false
})

// 密码修改表单数据
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 管理员信息
const adminInfo = ref({
  username: '',
  realName: '',
  role: '',
  avatar: ''
})

// 密码验证错误信息
const passwordErrors = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})



// 管理员列表数据
const adminList = ref([])
const loading = ref(false)
const errorMessage = ref('')

// 企业列表数据
const companyList = ref([])
const companyLoading = ref(false)
const companyErrorMessage = ref('')

// 企业资料修改申请数据
const modificationList = ref([])
const modificationLoading = ref(false)
const modificationErrorMessage = ref('')
const modificationCurrentPage = ref(1)
const modificationPageSize = ref(5)
const totalModifications = ref(0)

// 搜索功能数据
const searchType = ref('username')
const searchKeyword = ref('')
const companySearchType = ref('companyName')
const companySearchKeyword = ref('')

// 批量删除功能数据
const selectedAdmins = ref([])
const selectedCompanies = ref([])

// 分页功能数据
const currentPage = ref(1)
const pageSize = ref(5)
const totalAdmins = ref(0)
const companyCurrentPage = ref(1)
const companyPageSize = ref(5)
const totalCompanies = ref(0)
const userCurrentPage = ref(1)
const userPageSize = ref(5)
const totalUsers = ref(0)

// 用户列表数据
const userList = ref([])
const userLoading = ref(false)
const userErrorMessage = ref('')

// 用户搜索功能数据
const userSearchType = ref('username')
const userSearchKeyword = ref('')

// 用户批量删除功能数据
const selectedUsers = ref([])

// 职位列表数据
const jobList = ref([])
const jobLoading = ref(false)
const jobErrorMessage = ref('')
const jobCurrentPage = ref(1)
const jobPageSize = ref(5)
const totalJobs = ref(0)

// 职位搜索功能数据
const jobSearchType = ref('title')
const jobSearchKeyword = ref('')

// 职位批量删除功能数据
const selectedJobs = ref([])

// 岗位投递记录数据
const deliveryList = ref([])
const deliveryLoading = ref(false)
const deliveryErrorMessage = ref('')
const deliveryCurrentPage = ref(1)
const deliveryPageSize = ref(5)
const totalDeliveries = ref(0)
const showResumeModal = ref(false)
const currentResume = ref(null)

// 企业详情模态框数据
const showCompanyModal = ref(false)
const currentCompany = ref(null)
const companyDetailLoading = ref(false)

// 岗位详情模态框数据
const showJobModal = ref(false)
const currentJob = ref(null)
const jobDetailLoading = ref(false)

// 岗位投递搜索功能数据
const deliverySearchType = ref('companyName')
const deliverySearchKeyword = ref('')

// 公告列表数据
const noticeList = ref([])
const noticeLoading = ref(false)
const noticeErrorMessage = ref('')
const noticeCurrentPage = ref(1)
const noticePageSize = ref(10)
const totalNotices = ref(0)

// 公告搜索功能数据
const noticeSearchType = ref('title')
const noticeSearchKeyword = ref('')

// 公告批量删除功能数据
const selectedNotices = ref([])

// 公告弹窗数据
const showNoticeModal = ref(false)
const isEditNotice = ref(false)
const formNotice = ref({
  id: null,
  title: '',
  content: '',
  publishTime: '',
  type: 'system',
  status: 1
})

// 日志列表数据
const logList = ref([])
const logLoading = ref(false)
const logErrorMessage = ref('')
const logCurrentPage = ref(1)
const logPageSize = ref(10)
const totalLogs = ref(0)

// 日志搜索功能数据
const logSearchType = ref('action')
const logSearchKeyword = ref('')

// 日志批量删除功能数据
const selectedLogIds = ref([])
const isLogAllSelected = ref(false)

// 意见反馈列表数据
const feedbackList = ref([])
const feedbackLoading = ref(false)
const feedbackErrorMessage = ref('')
const feedbackCurrentPage = ref(1)
const feedbackPageSize = ref(5)
const totalFeedbacks = ref(0)

// 意见反馈搜索功能数据
const feedbackSearchType = ref('type')
const feedbackSearchKeyword = ref('')

// 意见反馈回复弹窗数据
const showFeedbackReplyModal = ref(false)
const currentFeedback = ref(null)
const replyContent = ref('')
const replyError = ref('')

// 行业信息列表数据
const industryList = ref([])
const industryLoading = ref(false)
const industryErrorMessage = ref('')
const industryCurrentPage = ref(1)
const industryPageSize = ref(5)
const totalIndustries = ref(0)

// 行业信息搜索功能数据
const industrySearchType = ref('industryName')
const industrySearchKeyword = ref('')

// 行业信息批量删除功能数据
const selectedIndustries = ref([])

// 行业信息弹窗数据
const showIndustryModal = ref(false)
const isEditIndustry = ref(false)
const formIndustry = ref({
  id: null,
  industryName: '',
  industryDesc: ''
})

// 轮播图列表数据
const carouselList = ref([])
const carouselLoading = ref(false)
const carouselErrorMessage = ref('')
const totalCarousels = ref(0)
const carouselCurrentPage = ref(1)
const carouselPageSize = ref(10)
const carouselSearchKeyword = ref('')
const carouselSearchType = ref('title')
const selectedCarousels = ref([])
const showCarouselModal = ref(false)
const isEditCarousel = ref(false)
const formCarousel = ref({
  id: null,
  title: '',
  imageUrl: '',
  sortOrder: 0,
  status: 1,
  startTime: '',
  endTime: ''
})

// 富文本编辑器配置
const quillOptions = ref({
  theme: 'snow',
  modules: {
    toolbar: [
      ['bold', 'italic', 'underline', 'strike'],
      ['blockquote', 'code-block'],
      [{ 'list': 'ordered'}, { 'list': 'bullet' }],
      [{ 'indent': '-1'}, { 'indent': '+1' }],
      [{ 'size': ['small', false, 'large', 'huge'] }],
      [{ 'header': [1, 2, 3, 4, 5, 6, false] }],
      [{ 'color': [] }, { 'background': [] }],
      [{ 'font': [] }],
      [{ 'align': [] }],
      ['clean']
    ]
  }
})

// 图片预览相关数据
const showImagePreview = ref(false)
const previewImageUrl = ref('')

// 图片预览方法
const previewImage = (imageUrl) => {
  previewImageUrl.value = imageUrl
  showImagePreview.value = true
}

// 关闭图片预览
const closeImagePreview = () => {
  showImagePreview.value = false
  previewImageUrl.value = ''
}

// 更新公告内容
const updateNoticeContent = (content) => {
  // 直接更新formNotice.content
  formNotice.value.content = content
}

// 切换菜单项
const switchMenu = (menuKey) => {
  activeMenu.value = menuKey
  activeSubMenu.value = ''
}

// 切换子菜单项
const switchSubMenu = (subMenuKey) => {
  activeSubMenu.value = subMenuKey
  activeMenu.value = ''
  
  // 如果切换到管理员信息菜单，获取管理员列表数据
  if (subMenuKey === 'admin-info') {
    fetchAdminList()
  }
  // 如果切换到企业信息菜单，获取企业列表数据
  else if (subMenuKey === 'company-info') {
    fetchCompanyList()
  }
  // 如果切换到资质审核菜单，获取资质审核申请列表数据
  else if (subMenuKey === 'company-modification-audit') {
    fetchModificationList()
  }
  // 如果切换到用户信息菜单，获取用户列表数据
  else if (subMenuKey === 'user-info') {
    fetchUserList()
  }
  // 如果切换到职位信息菜单，获取职位列表数据
  else if (subMenuKey === 'job-info') {
    fetchJobList()
  }
  // 如果切换到岗位投递菜单，获取投递记录数据
  else if (subMenuKey === 'job-application') {
    fetchDeliveryList()
  }
  // 如果切换到系统公告菜单，获取公告列表数据
  else if (subMenuKey === 'system-notice') {
    fetchNoticeList()
  }
  // 如果切换到日志管理菜单，获取日志列表数据
  else if (subMenuKey === 'log-management') {
    fetchLogList()
  }
  // 如果切换到行业信息菜单，获取行业信息列表数据
  else if (subMenuKey === 'industry-info') {
    fetchIndustryList()
  }
  // 如果切换到轮播图菜单，获取轮播图列表数据
  else if (subMenuKey === 'carousel') {
    fetchCarouselList()
  }
  // 如果切换到意见反馈菜单，获取意见反馈列表数据
  else if (subMenuKey === 'feedback-management') {
    fetchFeedbackList()
  }
}

// 切换子菜单展开状态
const toggleSubMenu = (menuKey) => {
  expandedMenus.value[menuKey] = !expandedMenus.value[menuKey]
}

// 退出登录
const logout = () => {
  localStorage.removeItem('admin_token')
  localStorage.removeItem('admin_info')
  router.push('/login')
}

// 跳转到个人资料
const goToProfile = () => {
  activeMenu.value = 'profile'
  activeSubMenu.value = ''
  fetchAdminInfo()
}

// 获取当前管理员信息
const fetchAdminInfo = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }

    const response = await fetch('/api/admin/current', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })

    const data = await response.json()

    if (response.ok && data.code === 200) {
      adminInfo.value = {
        username: data.data.username || '',
        realName: data.data.realName || '',
        role: data.data.role || '',
        avatar: data.data.avatar || ''
      }
    }
  } catch (error) {
  }
}

// 处理管理员头像上传
const handleAdminAvatarUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) {
    return
  }

  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }

    const formData = new FormData()
    formData.append('file', file)

    const uploadResponse = await fetch('/api/upload/image', {
      method: 'POST',
      headers: {
        'X-Access-Token': `Bearer ${token}`
      },
      body: formData
    })

    const uploadData = await uploadResponse.json()

    if (uploadResponse.ok && uploadData.code === 200) {
      const imageUrl = uploadData.data.url

      const updateResponse = await fetch('/api/admin/update-avatar', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-Access-Token': `Bearer ${token}`
        },
        body: JSON.stringify({
          avatar: imageUrl
        })
      })

      const updateData = await updateResponse.json()

      if (updateResponse.ok && updateData.code === 200) {
        adminInfo.value.avatar = imageUrl
        alert('头像更新成功')
      } else {
        alert(`更新头像失败：${updateData.message || '未知错误'}`)
      }
    } else {
      alert(`图片上传失败：${uploadData.message || '未知错误'}`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  } finally {
    event.target.value = ''
  }
}

// 保存管理员资料
const saveAdminProfile = async () => {
  alert('头像已自动保存，其他信息不可修改')
}

// 验证密码字段是否为空
const validatePasswordField = (fieldName, value) => {
  if (!value || value.trim() === '') {
    if (fieldName === 'oldPassword') {
      passwordErrors.value.oldPassword = '请输入当前密码'
    } else if (fieldName === 'newPassword') {
      passwordErrors.value.newPassword = '请输入新密码'
    } else if (fieldName === 'confirmPassword') {
      passwordErrors.value.confirmPassword = '请确认新密码'
    }
  } else {
    passwordErrors.value[fieldName] = ''
  }
}

// 切换到修改密码页面
const goToChangePassword = () => {
  activeMenu.value = 'change-password'
  activeSubMenu.value = ''
  // 重置密码表单
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  // 重置错误提示
  passwordErrors.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

// 提交密码修改
const submitChangePassword = async () => {
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/admin/change-password', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(passwordForm.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert('密码修改成功，请重新登录')
      // 跳转到登录页面重新登录
      logout()
    } else {
      alert(data.message || '密码修改失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 获取管理员列表数据
const fetchAdminList = async () => {
  loading.value = true
  errorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', currentPage.value)
    params.append('pageSize', pageSize.value)
    params.append('searchType', searchType.value)
    if (searchKeyword.value) {
      params.append('keyword', searchKeyword.value)
    }
    
    const response = await fetch(`/api/admin/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      const admins = data.data.list || []
      adminList.value = admins.map(admin => ({
        ...admin,
        avatar: admin.avatar ? 
          (admin.avatar.startsWith('http') ? admin.avatar : `${admin.avatar}`) : 
          ''
      }))
      totalAdmins.value = data.data.total || 0
    } else {
      errorMessage.value = data.message || '获取管理员列表失败'
      adminList.value = []
      totalAdmins.value = 0
    }
  } catch (error) {
    errorMessage.value = '网络错误，请稍后重试'
    adminList.value = []
    totalAdmins.value = 0
  } finally {
    loading.value = false
  }
}

// 页面加载时，如果当前激活的是管理员信息或企业信息菜单，则获取对应数据
onMounted(() => {
  fetchAdminInfo()
  if (activeSubMenu.value === 'admin-info') {
    fetchAdminList()
  } else if (activeSubMenu.value === 'company-info') {
    fetchCompanyList()
  } else if (activeSubMenu.value === 'user-info') {
    fetchUserList()
  } else if (activeSubMenu.value === 'system-notice') {
    fetchNoticeList()
  } else if (activeSubMenu.value === 'industry-info') {
    fetchIndustryList()
  } else if (activeSubMenu.value === 'carousel') {
    fetchCarouselList()
  } else if (activeSubMenu.value === 'feedback-management') {
    fetchFeedbackList()
  }
})

// 格式化日期时间
const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return '-'
  const date = new Date(dateTimeString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const formatDeliveryStatus = (status) => {
  const statusMap = {
    0: '待查看',
    1: '已查看',
    2: '通过初筛',
    3: '面试中',
    4: '已录用',
    5: '不合适'
  }
  return statusMap[status] || '-'
}

const goToCompanyDetail = async (companyId) => {
  if (!companyId) return
  await fetchCompanyDetail(companyId)
  showCompanyModal.value = true
}

const goToJobDetail = async (jobId) => {
  if (!jobId) return
  await fetchJobDetail(jobId)
  showJobModal.value = true
}

// 剥离HTML标签函数
const stripHtmlTags = (htmlString) => {
  if (!htmlString) return ''
  // 使用正则表达式移除HTML标签
  return htmlString.replace(/<[^>]*>/g, '')
}

// 搜索功能
const handleSearch = () => {
  // 搜索时重置为第一页
  currentPage.value = 1
  fetchAdminList()
}

const handleReset = () => {
  searchType.value = 'username'
  searchKeyword.value = ''
  currentPage.value = 1
  fetchAdminList()
}

// 批量删除功能
const handleBatchDelete = async () => {
  if (selectedAdmins.value.length === 0) {
    alert('请选择要删除的管理员')
    return
  }
  
  if (!confirm('确定要删除选中的管理员吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/admin/batch-delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(selectedAdmins.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 清空选中列表
      selectedAdmins.value = []
      // 重新获取管理员列表
      fetchAdminList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 全选/取消全选
const toggleSelectAll = (event) => {
  if (event.target.checked) {
    // 全选
    selectedAdmins.value = adminList.value.map(admin => admin.id)
  } else {
    // 取消全选
    selectedAdmins.value = []
  }
}

// 单个管理员选中/取消选中
const toggleAdminSelection = (adminId) => {
  const index = selectedAdmins.value.indexOf(adminId)
  if (index > -1) {
    // 取消选中
    selectedAdmins.value.splice(index, 1)
  } else {
    // 选中
    selectedAdmins.value.push(adminId)
  }
}

// 操作列功能
const handleResetPassword = async (adminId) => {
  if (!confirm('确定要重置该管理员密码吗？默认密码将设为123456')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/admin/reset-password/${adminId}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取管理员列表
      fetchAdminList()
    } else {
      alert(data.message || '重置密码失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const handleDeleteAdmin = async (adminId) => {
  if (!confirm('确定要删除该管理员吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/admin/${adminId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取管理员列表
      fetchAdminList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 分页功能
const handlePageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalAdmins.value / pageSize.value)) {
    return
  }
  currentPage.value = page
  fetchAdminList()
}

// 企业列表数据获取
const fetchCompanyList = async () => {
  companyLoading.value = true
  companyErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', companyCurrentPage.value)
    params.append('pageSize', companyPageSize.value)
    params.append('searchType', companySearchType.value)
    if (companySearchKeyword.value) {
      params.append('keyword', companySearchKeyword.value)
    }
    
    const response = await fetch(`/api/company/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      const companies = data.data.list || []
      companyList.value = companies.map(company => ({
        ...company,
        logo: company.logo ? 
          (company.logo.startsWith('http') ? company.logo : `${company.logo}`) : 
          '',
        selectedAuditStatus: '' // 初始化下拉选择值
      }))
      totalCompanies.value = data.data.total || 0
    } else {
      companyErrorMessage.value = data.message || '获取企业列表失败'
      companyList.value = []
      totalCompanies.value = 0
    }
  } catch (error) {
    companyErrorMessage.value = '网络错误，请稍后重试'
    companyList.value = []
    totalCompanies.value = 0
  } finally {
    companyLoading.value = false
  }
}

// 获取资质审核申请列表
const fetchModificationList = async () => {
  modificationLoading.value = true
  modificationErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('page', modificationCurrentPage.value)
    params.append('pageSize', modificationPageSize.value)
    
    const response = await fetch(`/api/company-modification/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      modificationList.value = data.data.list || []
      totalModifications.value = data.data.total || 0
    } else {
      modificationErrorMessage.value = data.message || '获取资质审核申请列表失败'
      modificationList.value = []
      totalModifications.value = 0
    }
  } catch (error) {
    modificationErrorMessage.value = '网络错误，请稍后重试'
    modificationList.value = []
    totalModifications.value = 0
  } finally {
    modificationLoading.value = false
  }
}

// 企业资料修改分页功能
const handleModificationPageChange = (page) => {
  modificationCurrentPage.value = page
  fetchModificationList()
}

// 查看企业资料修改详情
const handleViewModification = async (id) => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/company-modification/detail/${id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      const modification = data.data
      let detailInfo = '企业资料修改详情：\n\n'
      detailInfo += `企业名称：${modification.companyName}\n`
      detailInfo += `行业：${modification.industry || '未修改'}\n`
      detailInfo += `规模：${modification.scale || '未修改'}\n`
      detailInfo += `融资阶段：${modification.financingStage || '未修改'}\n`
      detailInfo += `城市：${modification.city || '未修改'}\n`
      detailInfo += `地址：${modification.address || '未修改'}\n`
      detailInfo += `联系电话：${modification.contactPhone || '未修改'}\n`
      detailInfo += `联系邮箱：${modification.contactEmail || '未修改'}\n`
      detailInfo += `企业简介：${modification.description || '未修改'}\n`
      detailInfo += `Logo：${modification.logo ? '已修改' : '未修改'}\n`
      detailInfo += `审核状态：${modification.auditStatus === 0 ? '待审核' : modification.auditStatus === 1 ? '审核通过' : '审核不通过'}\n`
      detailInfo += `创建时间：${formatDateTime(modification.createTime)}\n`
      if (modification.auditRemark) {
        detailInfo += `审核备注：${modification.auditRemark}\n`
      }
      alert(detailInfo)
    } else {
      alert(`获取修改详情失败：${data.message || '未知错误'}`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 审核通过企业资料修改
const handleApproveModification = async (id) => {
  if (!confirm('确定要审核通过该修改申请吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/company-modification/approve/${id}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert('审核通过成功')
      fetchModificationList()
    } else {
      alert(`审核通过失败：${data.message || '未知错误'}`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 审核拒绝企业资料修改
const handleRejectModification = async (id) => {
  const remark = prompt('请输入拒绝原因（可选）：')
  if (remark === null) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/company-modification/reject/${id}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({
        auditRemark: remark || ''
      })
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert('审核拒绝成功')
      fetchModificationList()
    } else {
      alert(`审核拒绝失败：${data.message || '未知错误'}`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 企业搜索功能
const handleCompanySearch = () => {
  // 搜索时重置为第一页
  companyCurrentPage.value = 1
  fetchCompanyList()
}

const handleCompanyReset = () => {
  companySearchType.value = 'companyName'
  companySearchKeyword.value = ''
  companyCurrentPage.value = 1
  fetchCompanyList()
}

// 企业批量删除功能
const handleCompanyBatchDelete = async () => {
  if (selectedCompanies.value.length === 0) {
    alert('请选择要删除的企业')
    return
  }
  
  if (!confirm('确定要删除选中的企业吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/company/batch-delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(selectedCompanies.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 清空选中列表
      selectedCompanies.value = []
      // 重新获取企业列表
      fetchCompanyList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 企业全选/取消全选
const toggleCompanySelectAll = (event) => {
  if (event.target.checked) {
    // 全选
    selectedCompanies.value = companyList.value.map(company => company.id)
  } else {
    // 取消全选
    selectedCompanies.value = []
  }
}

// 单个企业选中/取消选中
const toggleCompanySelection = (companyId) => {
  const index = selectedCompanies.value.indexOf(companyId)
  if (index > -1) {
    // 取消选中
    selectedCompanies.value.splice(index, 1)
  } else {
    // 选中
    selectedCompanies.value.push(companyId)
  }
}

// 企业重置密码功能
const handleCompanyResetPassword = async (companyId) => {
  if (!confirm('确定要重置该企业的密码吗？默认密码将设为123456')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/company/reset-password/${companyId}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取企业列表
      fetchCompanyList()
    } else {
      alert(data.message || '重置密码失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 企业启用/禁用状态更新功能
const handleCompanyUpdateStatus = async (companyId, currentStatus) => {
  const newStatus = currentStatus === 1 ? 0 : 1
  const statusText = newStatus === 1 ? '启用' : '禁用'
  
  if (!confirm(`确定要${statusText}该企业吗？`)) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('status', newStatus)
    
    const response = await fetch(`/api/company/update-status/${companyId}?${params.toString()}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取企业列表
      fetchCompanyList()
    } else {
      alert(data.message || `更新${statusText}状态失败`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 企业审核下拉列表选择处理函数
const handleCompanyAuditSelect = async (companyId, newAuditStatus) => {
  if (!newAuditStatus) return; // 忽略初始空值
  await handleCompanyUpdateAuditStatus(companyId, parseInt(newAuditStatus));
  // 重置选择以刷新下拉框显示
  const company = companyList.value.find(c => c.id === companyId);
  if (company) company.selectedAuditStatus = '';
}

// 企业审核状态更新功能
const handleCompanyUpdateAuditStatus = async (companyId, newAuditStatus) => {
  let statusText = ''
  if (newAuditStatus === 1) {
    statusText = '审核通过'
  } else if (newAuditStatus === 2) {
    statusText = '审核不通过'
  } else {
    statusText = '取消审核'
  }
  
  if (!confirm(`确定要${statusText}该企业吗？`)) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('auditStatus', newAuditStatus)
    
    const response = await fetch(`/api/company/update-audit-status/${companyId}?${params.toString()}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取企业列表
      fetchCompanyList()
    } else {
      alert(data.message || `${statusText}失败`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 单个企业删除功能
const handleDeleteCompany = async (companyId) => {
  if (!confirm('确定要删除该企业吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/company/${companyId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取企业列表
      fetchCompanyList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 企业分页功能
const handleCompanyPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalCompanies.value / companyPageSize.value)) {
    return
  }
  companyCurrentPage.value = page
  fetchCompanyList()
}

// 获取用户列表数据
const fetchUserList = async () => {
  userLoading.value = true
  userErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', userCurrentPage.value)
    params.append('pageSize', userPageSize.value)
    params.append('searchType', userSearchType.value)
    if (userSearchKeyword.value) {
      params.append('keyword', userSearchKeyword.value)
    }
    
    const response = await fetch(`/api/user/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      const users = data.data.list || []
      userList.value = users.map(user => ({
        ...user,
        avatar: user.avatar ? 
          (user.avatar.startsWith('http') ? user.avatar : `${user.avatar}`) : 
          ''
      }))
      totalUsers.value = data.data.total || 0
    } else {
      userErrorMessage.value = data.message || '获取用户列表失败'
      userList.value = []
      totalUsers.value = 0
    }
  } catch (error) {
    userErrorMessage.value = '网络错误，请稍后重试'
    userList.value = []
    totalUsers.value = 0
  } finally {
    userLoading.value = false
  }
}

// 用户搜索功能
const handleUserSearch = () => {
  // 搜索时重置为第一页
  userCurrentPage.value = 1
  fetchUserList()
}

const handleUserReset = () => {
  userSearchType.value = 'username'
  userSearchKeyword.value = ''
  userCurrentPage.value = 1
  fetchUserList()
}

// 用户批量删除功能
const handleUserBatchDelete = async () => {
  if (selectedUsers.value.length === 0) {
    alert('请选择要删除的用户')
    return
  }
  
  if (!confirm('确定要删除选中的用户吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/user/batch-delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(selectedUsers.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 清空选中列表
      selectedUsers.value = []
      // 重新获取用户列表
      fetchUserList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 用户全选/取消全选
const toggleUserSelectAll = (event) => {
  if (event.target.checked) {
    // 全选
    selectedUsers.value = userList.value.map(user => user.id)
  } else {
    // 取消全选
    selectedUsers.value = []
  }
}

// 单个用户选中/取消选中
const toggleUserSelection = (userId) => {
  const index = selectedUsers.value.indexOf(userId)
  if (index > -1) {
    // 取消选中
    selectedUsers.value.splice(index, 1)
  } else {
    // 选中
    selectedUsers.value.push(userId)
  }
}

// 用户重置密码功能
const handleUserResetPassword = async (userId) => {
  if (!confirm('确定要重置该用户密码吗？默认密码将设为123456')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/user/reset-password/${userId}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取用户列表
      fetchUserList()
    } else {
      alert(data.message || '重置密码失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 用户启用/禁用状态更新功能
const handleUserUpdateStatus = async (userId, currentStatus) => {
  const newStatus = currentStatus === 1 ? 0 : 1
  const statusText = newStatus === 1 ? '启用' : '禁用'
  
  if (!confirm(`确定要${statusText}该用户吗？`)) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('status', newStatus)
    
    const response = await fetch(`/api/user/update-status/${userId}?${params.toString()}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取用户列表
      fetchUserList()
    } else {
      alert(data.message || `更新${statusText}状态失败`)
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 单个用户删除功能
const handleDeleteUser = async (userId) => {
  if (!confirm('确定要删除该用户吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/user/${userId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取用户列表
      fetchUserList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 用户分页功能
const handleUserPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalUsers.value / userPageSize.value)) {
    return
  }
  userCurrentPage.value = page
  fetchUserList()
}

// 获取职位列表数据
const fetchJobList = async () => {
  jobLoading.value = true
  jobErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', jobCurrentPage.value)
    params.append('pageSize', jobPageSize.value)
    
    // 如果选择了状态筛选
    if (jobSearchType.value === 'status') {
      if (jobSearchKeyword.value === '待审核') {
        params.append('status', 0)
      } else if (jobSearchKeyword.value === '审核通过') {
        params.append('status', 1)
      } else if (jobSearchKeyword.value === '审核不通过') {
        params.append('status', 2)
      }
    } else if (jobSearchKeyword.value) {
      // 其他搜索条件使用searchType和keyword参数
      params.append('searchType', jobSearchType.value)
      params.append('keyword', jobSearchKeyword.value)
    }
    
    const response = await fetch(`/api/job/admin/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      jobList.value = data.data.list.map(job => ({
        ...job,
        selectedStatus: ''
      }))
      totalJobs.value = data.data.total
    } else {
      jobErrorMessage.value = data.message || '获取职位列表失败'
    }
  } catch (error) {
    jobErrorMessage.value = '网络错误，请稍后重试'
  } finally {
    jobLoading.value = false
  }
}

// 职位搜索功能
const handleJobSearch = () => {
  jobCurrentPage.value = 1
  fetchJobList()
}

// 职位重置功能
const handleJobReset = () => {
  jobSearchType.value = 'title'
  jobSearchKeyword.value = ''
  jobCurrentPage.value = 1
  fetchJobList()
}

// 获取岗位投递记录列表
const fetchDeliveryList = async () => {
  deliveryLoading.value = true
  deliveryErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('page', deliveryCurrentPage.value)
    params.append('pageSize', deliveryPageSize.value)
    
    if (deliverySearchKeyword.value) {
      params.append('keyword', deliverySearchKeyword.value)
      params.append('searchType', deliverySearchType.value)
    }
    
    const response = await fetch(`/api/delivery/admin-all?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      deliveryList.value = data.data.list || data.data
      totalDeliveries.value = data.data.total || data.data.length
    } else {
      deliveryErrorMessage.value = data.message || '获取投递记录失败'
    }
  } catch (error) {
    deliveryErrorMessage.value = '网络错误，请稍后重试'
  } finally {
    deliveryLoading.value = false
  }
}

// 岗位投递搜索功能
const handleDeliverySearch = () => {
  deliveryCurrentPage.value = 1
  fetchDeliveryList()
}

// 岗位投递重置功能
const handleDeliveryReset = () => {
  deliverySearchType.value = 'companyName'
  deliverySearchKeyword.value = ''
  deliveryCurrentPage.value = 1
  fetchDeliveryList()
}

// 预览简历
const previewResume = async (delivery) => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      alert('请先登录')
      return
    }

    const response = await fetch(`/api/resume/admin-view/${delivery.id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })

    const data = await response.json()

    if (data.code === 200 && data.data) {
      currentResume.value = data.data
      showResumeModal.value = true
    } else {
      alert(data.message || '获取简历失败')
    }
  } catch (error) {
    alert('获取简历失败，请稍后重试')
  }
}

// 关闭简历模态框
const closeResumeModal = () => {
  showResumeModal.value = false
  currentResume.value = null
}

// 格式化简历薪资
const formatResumeSalary = (resumeData) => {
  if (resumeData.expectedSalaryMin && resumeData.expectedSalaryMax) {
    return `${resumeData.expectedSalaryMin} - ${resumeData.expectedSalaryMax} 元`
  }
  return resumeData.expectedSalary || '未填写'
}

// 格式化岗位薪资
const formatJobSalary = (min, max, unit) => {
  if (!min && !max) return '薪资面议'
  if (!unit) unit = '元/月'
  if (min && max) {
    return `${min}-${max} ${unit}`
  }
  return min ? `${min}+ ${unit}` : `${max} ${unit}`
}

// 格式化工作经验
const formatJobExperience = (exp) => {
  if (!exp) return '经验不限'
  return exp
}

// 获取简历文件名
const getResumeFileName = (path) => {
  if (!path) return ''
  const parts = path.split('/')
  return parts[parts.length - 1]
}

// 打开附件
const openAttachment = (attachmentPath) => {
  if (!attachmentPath) {
    alert('附件路径不存在')
    return
  }
  window.open(attachmentPath, '_blank')
}

// 获取企业详情
const fetchCompanyDetail = async (companyId) => {
  companyDetailLoading.value = true
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }

    const response = await fetch(`/api/company/detail/${companyId}`, {
      method: 'GET',
      headers: {
        'X-Access-Token': `Bearer ${token}`
      }
    })

    const data = await response.json()
    if (data.code === 200 && data.data) {
      currentCompany.value = data.data
    } else {
      alert(data.message || '获取企业详情失败')
      currentCompany.value = null
    }
  } catch (error) {
    alert('获取企业详情失败，请稍后重试')
    currentCompany.value = null
  } finally {
    companyDetailLoading.value = false
  }
}

// 关闭企业详情模态框
const closeCompanyModal = () => {
  showCompanyModal.value = false
  currentCompany.value = null
}

// 获取岗位详情
const fetchJobDetail = async (jobId) => {
  jobDetailLoading.value = true
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }

    const response = await fetch(`/api/job/detail/${jobId}`, {
      method: 'GET',
      headers: {
        'X-Access-Token': `Bearer ${token}`
      }
    })

    const data = await response.json()
    if (data.code === 200 && data.data) {
      currentJob.value = data.data
    } else {
      alert(data.message || '获取岗位详情失败')
      currentJob.value = null
    }
  } catch (error) {
    alert('获取岗位详情失败，请稍后重试')
    currentJob.value = null
  } finally {
    jobDetailLoading.value = false
  }
}

// 关闭岗位详情模态框
const closeJobModal = () => {
  showJobModal.value = false
  currentJob.value = null
}

// 职位审核功能
const handleJobAuditSelect = async (jobId, status) => {
  if (!status) return
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/job/admin/approve/${jobId}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({ status: parseInt(status) })
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      fetchJobList()
    } else {
      alert(data.message || '审核失败')
      // 重置下拉框
      const job = jobList.value.find(j => j.id === jobId)
      if (job) {
        job.selectedStatus = ''
      }
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
    const job = jobList.value.find(j => j.id === jobId)
    if (job) {
      job.selectedStatus = ''
    }
  }
}

// 职位删除功能
const handleDeleteJob = async (jobId) => {
  if (!confirm('确定要删除该职位吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/job/admin/delete/${jobId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      fetchJobList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 职位批量删除功能
const handleJobBatchDelete = async () => {
  if (selectedJobs.value.length === 0) {
    alert('请先选择要删除的职位')
    return
  }
  
  if (!confirm(`确定要删除选中的 ${selectedJobs.value.length} 个职位吗？`)) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/job/admin/batch-delete', {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({ ids: selectedJobs.value })
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      selectedJobs.value = []
      fetchJobList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 职位选择功能
const toggleJobSelection = (jobId) => {
  const index = selectedJobs.value.indexOf(jobId)
  if (index > -1) {
    selectedJobs.value.splice(index, 1)
  } else {
    selectedJobs.value.push(jobId)
  }
}

// 职位全选功能
const toggleJobSelectAll = (event) => {
  if (event.target.checked) {
    selectedJobs.value = jobList.value.map(job => job.id)
  } else {
    selectedJobs.value = []
  }
}

// 职位分页功能
const handleJobPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalJobs.value / jobPageSize.value)) {
    return
  }
  jobCurrentPage.value = page
  fetchJobList()
}

// 岗位投递分页功能
const handleDeliveryPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalDeliveries.value / deliveryPageSize.value)) {
    return
  }
  deliveryCurrentPage.value = page
  fetchDeliveryList()
}

// 获取公告列表数据
const fetchNoticeList = async () => {
  noticeLoading.value = true
  noticeErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', noticeCurrentPage.value)
    params.append('pageSize', noticePageSize.value)
    if (noticeSearchKeyword.value) {
      params.append('keyword', noticeSearchKeyword.value)
    }
    
    const response = await fetch(`/api/announcement/list?${params.toString()}&_t=${Date.now()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      cache: 'no-cache'
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      noticeList.value = data.data.list || []
      totalNotices.value = data.data.total || 0
    } else {
      noticeErrorMessage.value = data.message || '获取公告列表失败'
      noticeList.value = []
      totalNotices.value = 0
    }
  } catch (error) {
    noticeErrorMessage.value = '网络错误，请稍后重试'
    noticeList.value = []
    totalNotices.value = 0
  } finally {
    noticeLoading.value = false
  }
}

// 公告搜索功能
const handleNoticeSearch = () => {
  // 搜索时重置为第一页
  noticeCurrentPage.value = 1
  fetchNoticeList()
}

const handleNoticeReset = () => {
  noticeSearchType.value = 'title'
  noticeSearchKeyword.value = ''
  noticeCurrentPage.value = 1
  fetchNoticeList()
}

// 日志管理方法

// 获取日志列表数据
const fetchLogList = async () => {
  logLoading.value = true
  logErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', logCurrentPage.value)
    params.append('pageSize', logPageSize.value)
    if (logSearchKeyword.value) {
      params.append('keyword', logSearchKeyword.value)
      params.append('searchType', logSearchType.value)
    }
    
    const response = await fetch(`/api/log/list?${params.toString()}&_t=${Date.now()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      cache: 'no-cache'
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      logList.value = data.data.list || []
      totalLogs.value = data.data.total || 0
    } else {
      logErrorMessage.value = data.message || '获取日志列表失败'
      logList.value = []
      totalLogs.value = 0
    }
  } catch (error) {
    logErrorMessage.value = '网络错误，请稍后重试'
    logList.value = []
    totalLogs.value = 0
  } finally {
    logLoading.value = false
  }
}

// 日志搜索功能
const handleLogSearch = () => {
  // 搜索时重置为第一页
  logCurrentPage.value = 1
  fetchLogList()
}

const handleLogReset = () => {
  logSearchType.value = 'action'
  logSearchKeyword.value = ''
  logCurrentPage.value = 1
  fetchLogList()
}

// 日志分页功能
const handleLogPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalLogs.value / logPageSize.value)) {
    return
  }
  logCurrentPage.value = page
  fetchLogList()
}

const getLogTypeText = (type) => {
  const typeMap = {
    'operation': '操作日志',
    'system': '系统日志',
    'error': '异常日志'
  }
  return typeMap[type] || (type ? type : '未知')
}

// 意见反馈列表获取
const fetchFeedbackList = async () => {
  feedbackLoading.value = true
  feedbackErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const params = new URLSearchParams()
    params.append('page', feedbackCurrentPage.value)
    params.append('pageSize', feedbackPageSize.value)
    if (feedbackSearchKeyword.value) {
      params.append('searchType', feedbackSearchType.value)
      params.append('keyword', feedbackSearchKeyword.value)
    }
    
    const response = await fetch(`/api/feedback/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      feedbackList.value = data.data.list || []
      totalFeedbacks.value = data.data.total || 0
    } else {
      feedbackErrorMessage.value = data.message || '获取反馈列表失败'
      feedbackList.value = []
      totalFeedbacks.value = 0
    }
  } catch (error) {
    feedbackErrorMessage.value = '网络错误，请稍后重试'
    feedbackList.value = []
    totalFeedbacks.value = 0
  } finally {
    feedbackLoading.value = false
  }
}

// 意见反馈搜索功能
const handleFeedbackSearch = () => {
  feedbackCurrentPage.value = 1
  fetchFeedbackList()
}

const handleFeedbackReset = () => {
  feedbackSearchType.value = 'type'
  feedbackSearchKeyword.value = ''
  feedbackCurrentPage.value = 1
  fetchFeedbackList()
}

// 意见反馈分页功能
const handleFeedbackPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalFeedbacks.value / feedbackPageSize.value)) {
    return
  }
  feedbackCurrentPage.value = page
  fetchFeedbackList()
}

// 获取用户类型文本
const getUserTypeText = (userType) => {
  const typeMap = {
    'jobseeker': '求职者',
    'company': '企业',
    'admin': '管理员'
  }
  return typeMap[userType] || (userType ? userType : '未知')
}

// 获取反馈类型文本
const getFeedbackTypeText = (type) => {
  const typeMap = {
    'technical': '技术问题',
    'optimization': '优化建议',
    'bug': 'Bug报告',
    'other': '其他'
  }
  return typeMap[type] || (type ? type : '未知')
}

// 获取反馈状态文本
const getFeedbackStatusText = (status) => {
  const statusMap = {
    0: '待处理',
    1: '处理中',
    2: '已完成'
  }
  return statusMap[status] || '未知'
}

// 处理反馈回复
const handleFeedbackReply = (feedback) => {
  currentFeedback.value = feedback
  replyContent.value = feedback.replyContent || ''
  replyError.value = ''
  showFeedbackReplyModal.value = true
}

// 关闭反馈回复弹窗
const closeFeedbackReplyModal = () => {
  showFeedbackReplyModal.value = false
  currentFeedback.value = null
  replyContent.value = ''
  replyError.value = ''
}

// 提交反馈回复
const submitFeedbackReply = async () => {
  if (!replyContent.value || replyContent.value.trim() === '') {
    replyError.value = '请填写回复内容'
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/feedback/${currentFeedback.value.id}/reply`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({
        replyContent: replyContent.value.trim()
      })
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert('回复成功')
      closeFeedbackReplyModal()
      fetchFeedbackList()
    } else {
      replyError.value = data.message || '回复失败'
    }
  } catch (error) {
    replyError.value = '网络错误，请稍后重试'
  }
}

// 状态下拉框变更处理
const handleFeedbackStatusChange = async (event, id, currentStatus) => {
  const newStatus = parseInt(event.target.value)
  if (newStatus === currentStatus) {
    return
  }
  await handleFeedbackUpdateStatus(id, newStatus)
}

// 更新反馈状态
const handleFeedbackUpdateStatus = async (id, status) => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/feedback/${id}/status`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({
        status: status
      })
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      fetchFeedbackList()
    } else {
      alert(data.message || '更新状态失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 日志批量删除功能
const toggleLogSelectAll = (event) => {
  if (event.target.checked) {
    selectedLogIds.value = logList.value.map(log => log.id)
    isLogAllSelected.value = true
  } else {
    selectedLogIds.value = []
    isLogAllSelected.value = false
  }
}

const handleLogBatchDelete = async () => {
  if (selectedLogIds.value.length === 0) {
    alert('请选择要删除的日志')
    return
  }

  if (!confirm(`确定要删除选中的 ${selectedLogIds.value.length} 条日志吗？此操作不可恢复`)) {
    return
  }

  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }

    const response = await fetch('/api/log/delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify({ ids: selectedLogIds.value })
    })

    const data = await response.json()

    if (response.ok && data.code === 200) {
      alert('删除成功')
      selectedLogIds.value = []
      isLogAllSelected.value = false
      fetchLogList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 新增公告功能
const handleNoticeAdd = () => {
  isEditNotice.value = false
  formNotice.value = {
    id: null,
    title: '',
    content: '',
    publishTime: ''
  }
  showNoticeModal.value = true
}

// 编辑公告功能
const handleNoticeEdit = (notice) => {
  isEditNotice.value = true
  
  // 处理日期时间格式，确保datetime-local输入框能正确显示
  let publishTime = ''
  if (notice.publishTime) {
    // 将ISO 8601格式转换为datetime-local期望的格式：yyyy-MM-dd'T'HH:mm
    const date = new Date(notice.publishTime)
    // 确保月份和日期是两位数
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    publishTime = `${year}-${month}-${day}T${hours}:${minutes}`
  }
  
  formNotice.value = {
    id: notice.id,
    title: notice.title,
    content: notice.content,
    type: notice.type || 'system',
    publishTime: publishTime,
    status: notice.status || 1
  }
  showNoticeModal.value = true
}

// 保存公告功能
const handleNoticeSave = async () => {
  if (!formNotice.value.title.trim()) {
    alert('请输入公告标题')
    return
  }
  
  // 处理Delta对象的空内容检查
  let contentToSend = ''
  let isContentEmpty = true
  
  if (formNotice.value.content && formNotice.value.content.ops) {
    // 检查Delta对象是否包含实际内容
    const hasContent = formNotice.value.content.ops.some(op => 
      typeof op.insert === 'string' && op.insert.trim() !== ''
    )
    
    if (hasContent) {
      // 检查Delta对象的ops数组
      const contentOp = formNotice.value.content.ops.find(op => typeof op.insert === 'string')
      if (contentOp) {
        // 如果找到字符串内容，直接使用
        contentToSend = contentOp.insert
      } else {
        // 否则尝试将整个Delta对象转换为JSON字符串
        try {
          contentToSend = JSON.stringify(formNotice.value.content)
        } catch (e) {
          contentToSend = ''
        }
      }
      isContentEmpty = false // 如果有内容，就认为不是空
    }
  } else if (typeof formNotice.value.content === 'string') {
    // 如果已经是字符串，直接使用
    contentToSend = formNotice.value.content
    isContentEmpty = contentToSend.trim() === ''
  }
  
  if (isContentEmpty) {
    alert('请输入公告内容')
    return
  }
  
  if (!formNotice.value.publishTime) {
    alert('请选择发布时间')
    return
  }
  
  // 检查编辑模式下是否有有效ID
  if (isEditNotice.value && !formNotice.value.id) {
    alert('编辑失败：缺少公告ID')
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 后端PUT接口不需要路径参数，而是在请求体中接收完整的Announcement对象
    const url = '/api/announcement'
    
    const method = isEditNotice.value ? 'PUT' : 'POST'
    
    const requestData = {
      title: formNotice.value.title,
      content: contentToSend,
      type: formNotice.value.type || 'system',
      publishTime: formNotice.value.publishTime,
      status: formNotice.value.status || 1
    }
    
    // 如果是编辑模式，确保包含ID
    if (isEditNotice.value) {
      // 确保id是数字类型
      requestData.id = Number(formNotice.value.id)
    }
    
    const response = await fetch(url, {
      method: method,
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(requestData),
      cache: 'no-cache'
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      showNoticeModal.value = false
      fetchNoticeList()
    } else {
      alert(data.message || '保存公告失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试。')
  }
}

// 删除公告功能
const handleDeleteNotice = async (noticeId) => {
  if (!confirm('确定要删除该公告吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/announcement/${noticeId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      fetchNoticeList()
    } else {
      alert(data.message || '删除公告失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 批量删除公告功能
const handleNoticeBatchDelete = async () => {
  if (selectedNotices.value.length === 0) {
    alert('请选择要删除的公告')
    return
  }
  
  if (!confirm('确定要删除选中的公告吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/announcement/batch-delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(selectedNotices.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 清空选中列表
      selectedNotices.value = []
      // 重新获取公告列表
      fetchNoticeList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 切换公告状态（发布/下架）功能
const handleToggleStatus = async (notice) => {
  if (!notice || !notice.id) {
    alert('操作失败：缺少公告信息')
    return
  }
  
  // 计算新状态：1→0，0→1
  const newStatus = notice.status === 1 ? 0 : 1
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/announcement/status/${notice.id}?status=${newStatus}`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取公告列表以更新状态
      fetchNoticeList()
    } else {
      alert(data.message || '状态更新失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 全选/取消全选公告
const toggleNoticeSelectAll = (event) => {
  if (event.target.checked) {
    // 全选
    selectedNotices.value = noticeList.value.map(notice => notice.id)
  } else {
    // 取消全选
    selectedNotices.value = []
  }
}

// 单个公告选中/取消选中
const toggleNoticeSelection = (noticeId) => {
  const index = selectedNotices.value.indexOf(noticeId)
  if (index > -1) {
    // 取消选中
    selectedNotices.value.splice(index, 1)
  } else {
    // 选中
    selectedNotices.value.push(noticeId)
  }
}

// 公告分页功能
const handleNoticePageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalNotices.value / noticePageSize.value)) {
    return
  }
  noticeCurrentPage.value = page
  fetchNoticeList()
}

// 获取行业信息列表数据
const fetchIndustryList = async () => {
  industryLoading.value = true
  industryErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    // 构建查询参数
    const params = new URLSearchParams()
    params.append('page', industryCurrentPage.value)
    params.append('pageSize', industryPageSize.value)
    if (industrySearchKeyword.value) {
      params.append('keyword', industrySearchKeyword.value)
    }
    
    const response = await fetch(`/api/industry/list?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      industryList.value = data.data.list || []
      totalIndustries.value = data.data.total || 0
    } else {
      industryErrorMessage.value = data.message || '获取行业信息列表失败'
      industryList.value = []
      totalIndustries.value = 0
    }
  } catch (error) {
    industryErrorMessage.value = '网络错误，请稍后重试'
    industryList.value = []
    totalIndustries.value = 0
  } finally {
    industryLoading.value = false
  }
}

// 行业信息搜索功能
const handleIndustrySearch = () => {
  // 搜索时重置为第一页
  industryCurrentPage.value = 1
  fetchIndustryList()
}

const handleIndustryReset = () => {
  industrySearchType.value = 'industryName'
  industrySearchKeyword.value = ''
  industryCurrentPage.value = 1
  fetchIndustryList()
}

// 行业信息批量删除功能
const handleIndustryBatchDelete = async () => {
  if (selectedIndustries.value.length === 0) {
    alert('请选择要删除的行业信息')
    return
  }
  
  if (!confirm('确定要删除选中的行业信息吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/industry/batch-delete', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(selectedIndustries.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 清空选中列表
      selectedIndustries.value = []
      // 重新获取行业信息列表
      fetchIndustryList()
    } else {
      alert(data.message || '批量删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 行业信息全选/取消全选
const toggleIndustrySelectAll = (event) => {
  if (event.target.checked) {
    // 全选
    selectedIndustries.value = industryList.value.map(industry => industry.id)
  } else {
    // 取消全选
    selectedIndustries.value = []
  }
}

// 单个行业信息选中/取消选中
const toggleIndustrySelection = (industryId) => {
  const index = selectedIndustries.value.indexOf(industryId)
  if (index > -1) {
    // 取消选中
    selectedIndustries.value.splice(index, 1)
  } else {
    // 选中
    selectedIndustries.value.push(industryId)
  }
}

// 行业信息新增功能
const handleIndustryAdd = () => {
  isEditIndustry.value = false
  formIndustry.value = {
    id: null,
    industryName: '',
    industryDesc: ''
  }
  showIndustryModal.value = true
}

// 行业信息编辑功能
const handleIndustryEdit = (industry) => {
  isEditIndustry.value = true
  formIndustry.value = {
    id: industry.id,
    industryName: industry.industryName,
    industryDesc: industry.industryDesc || ''
  }
  showIndustryModal.value = true
}

// 行业信息保存功能
const handleIndustrySave = async () => {
  if (!formIndustry.value.industryName || formIndustry.value.industryName.trim() === '') {
    alert('行业名称不能为空')
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const url = isEditIndustry.value 
      ? '/api/industry'
      : '/api/industry'
    
    const method = isEditIndustry.value ? 'PUT' : 'POST'
    
    const response = await fetch(url, {
      method: method,
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(formIndustry.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      showIndustryModal.value = false
      // 重新获取行业信息列表
      fetchIndustryList()
    } else {
      alert(data.message || (isEditIndustry.value ? '更新行业信息失败' : '新增行业信息失败'))
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 单个行业信息删除功能
const handleDeleteIndustry = async (industryId) => {
  if (!confirm('确定要删除该行业信息吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/industry/${industryId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      // 重新获取行业信息列表
      fetchIndustryList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

// 行业信息分页功能
const handleIndustryPageChange = (page) => {
  if (page < 1 || page > Math.ceil(totalIndustries.value / industryPageSize.value)) {
    return
  }
  industryCurrentPage.value = page
  fetchIndustryList()
}

// 轮播图相关功能
const fetchCarouselList = async () => {
  carouselLoading.value = true
  carouselErrorMessage.value = ''
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/carousel/list', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      const carousels = data.data || []
      carouselList.value = carousels.map(carousel => ({
        ...carousel,
        imageUrl: carousel.imageUrl ? 
          (carousel.imageUrl.startsWith('http') ? carousel.imageUrl : `${carousel.imageUrl}`) : 
          ''
      }))
      totalCarousels.value = carousels.length
    } else {
      carouselErrorMessage.value = data.message || '获取轮播图列表失败'
      carouselList.value = []
      totalCarousels.value = 0
    }
  } catch (error) {
    carouselErrorMessage.value = '网络错误，请稍后重试'
    carouselList.value = []
    totalCarousels.value = 0
  } finally {
    carouselLoading.value = false
  }
}

const handleCarouselSearch = () => {
  if (carouselSearchKeyword.value.trim() === '') {
    fetchCarouselList()
    return
  }
  
  const filteredList = carouselList.value.filter(carousel => {
    if (carouselSearchType.value === 'title') {
      return carousel.title.toLowerCase().includes(carouselSearchKeyword.value.toLowerCase())
    }
    return true
  })
  
  carouselList.value = filteredList
  totalCarousels.value = filteredList.length
  carouselCurrentPage.value = 1
}

const handleCarouselReset = () => {
  carouselSearchKeyword.value = ''
  carouselSearchType.value = 'title'
  fetchCarouselList()
}

const openAddCarouselModal = () => {
  isEditCarousel.value = false
  formCarousel.value = {
    id: null,
    title: '',
    imageUrl: '',
    sortOrder: 0,
    status: 1,
    startTime: '',
    endTime: ''
  }
  showCarouselModal.value = true
}

const openEditCarouselModal = (carousel) => {
  isEditCarousel.value = true
  formCarousel.value = {
    id: carousel.id,
    title: carousel.title,
    imageUrl: carousel.imageUrl,
    sortOrder: carousel.sortOrder,
    status: carousel.status,
    startTime: carousel.startTime ? carousel.startTime.slice(0, 16) : '',
    endTime: carousel.endTime ? carousel.endTime.slice(0, 16) : ''
  }
  showCarouselModal.value = true
}

const handleCarouselImageUpload = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const response = await fetch('/api/upload/image', {
      method: 'POST',
      body: formData
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      formCarousel.value.imageUrl = data.data.url
    } else {
      alert(data.message || '图片上传失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const handleCarouselSave = async () => {
  if (!formCarousel.value.title || formCarousel.value.title.trim() === '') {
    alert('标题不能为空')
    return
  }
  
  if (!formCarousel.value.imageUrl) {
    alert('请上传图片')
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const url = isEditCarousel.value 
      ? '/api/carousel/update'
      : '/api/carousel/add'
    
    const method = isEditCarousel.value ? 'PUT' : 'POST'
    
    const response = await fetch(url, {
      method: method,
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      },
      body: JSON.stringify(formCarousel.value)
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      showCarouselModal.value = false
      fetchCarouselList()
    } else {
      alert(data.message || (isEditCarousel.value ? '更新轮播图失败' : '新增轮播图失败'))
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const handleDeleteCarousel = async (carouselId) => {
  if (!confirm('确定要删除该轮播图吗？')) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/carousel/delete/${carouselId}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      alert(data.message)
      fetchCarouselList()
    } else {
      alert(data.message || '删除失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const toggleCarouselStatus = async (carousel) => {
  const newStatus = carousel.status === 1 ? 0 : 1
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch(`/api/carousel/status/${carousel.id}?status=${newStatus}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
      carousel.status = newStatus
    } else {
      alert(data.message || '更新状态失败')
    }
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const toggleCarouselSelection = (carouselId) => {
  const index = selectedCarousels.value.indexOf(carouselId)
  if (index > -1) {
    selectedCarousels.value.splice(index, 1)
  } else {
    selectedCarousels.value.push(carouselId)
  }
}

const toggleSelectAllCarousels = (event) => {
  if (event.target.checked) {
    selectedCarousels.value = carouselList.value.map(carousel => carousel.id)
  } else {
    selectedCarousels.value = []
  }
}

const handleBatchDeleteCarousels = async () => {
  if (selectedCarousels.value.length === 0) {
    alert('请先选择要删除的轮播图')
    return
  }
  
  if (!confirm(`确定要删除选中的 ${selectedCarousels.value.length} 个轮播图吗？`)) {
    return
  }
  
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const deletePromises = selectedCarousels.value.map(id => 
      fetch(`/api/carousel/delete/${id}`, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json',
          'X-Access-Token': `Bearer ${token}`
        }
      })
    )
    
    await Promise.all(deletePromises)
    
    alert('批量删除成功')
    selectedCarousels.value = []
    fetchCarouselList()
  } catch (error) {
    alert('网络错误，请稍后重试')
  }
}

const carouselPrevPage = () => {
  if (carouselCurrentPage.value > 1) {
    carouselCurrentPage.value--
  }
}

const carouselNextPage = () => {
  if (carouselCurrentPage.value * carouselPageSize.value < totalCarousels.value) {
    carouselCurrentPage.value++
  }
}

const overview = ref({
  companyCount: 0,
  jobCount: 0,
  userCount: 0,
  // 新增运营指标
  todayActiveUsers: 0,
  todayNewUsers: 0,
  todayDeliveries: 0,
  totalDeliveries: 0,
  conversionRate: {
    interviewRate: 0,
    hireRate: 0
  },
  entryRate: {
    entryRate: 0
  },
  // 新增卡片数据
  todayNewCompanies: 0,
  todayActiveCompanies: 0,
  todayNewJobs: 0
})

const industryChart = ref(null)
const popularityChart = ref(null)
const trendChart = ref(null)
const activityChart = ref(null)
const growthChart = ref(null)
const conversionChart = ref(null)

const fetchOverview = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/platform', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200) {
        overview.value = {
          companyCount: data.data.totalCompanies || 0,
          jobCount: data.data.totalJobs || 0,
          userCount: data.data.totalUsers || 0,
          todayActiveUsers: data.data.todayActiveUsers || 0,
          todayNewUsers: data.data.todayNewUsers || 0,
          todayDeliveries: data.data.todayDeliveries || 0,
          totalDeliveries: data.data.totalDeliveries || 0,
          conversionRate: data.data.conversionRate || { interviewRate: 0, hireRate: 0 },
          entryRate: data.data.entryRate || { entryRate: 0 },
          // 新增卡片数据
          todayNewCompanies: data.data.todayNewCompanies || 0,
          todayActiveCompanies: data.data.todayActiveCompanies || 0,
          todayNewJobs: data.data.todayNewJobs || 0
        }
      }
  } catch (error) {
  }
}

const fetchIndustryJobs = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/industry-jobs', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && industryChart.value) {
      const chart = echarts.init(industryChart.value)
      
      const chartData = data.data.map(item => ({
        name: item.name,
        value: item.value
      }))
      
      chart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '行业岗位分布',
            type: 'pie',
            radius: '50%',
            center: ['50%', '50%'],
            data: chartData,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const fetchJobPopularity = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/job-popularity', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && popularityChart.value) {
      const chart = echarts.init(popularityChart.value)
      
      const chartData = data.data.map(item => ({
        name: item.name,
        value: item.value
      }))
      
      chart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
            {
              name: '岗位投递热度',
              type: 'pie',
              radius: '45%',
              center: ['50%', '50%'],
              avoidLabelOverlap: false,
              itemStyle: {
                borderRadius: 10,
                borderColor: '#fff',
                borderWidth: 2
              },
              label: {
                show: true,
                position: 'outside',
                formatter: '{b}: {c} ({d}%)',
                fontSize: 12,
                fontWeight: 'normal'
              },
              emphasis: {
                label: {
                  show: true,
                  fontSize: 14,
                  fontWeight: 'bold'
                }
              },
              labelLine: {
                show: true,
                length: 15,
                length2: 20,
                smooth: true
              },
              data: chartData
            }
          ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const fetchDeliveryTrend = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/delivery-trend', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && trendChart.value) {
      const chart = echarts.init(trendChart.value)
      
      const dates = data.data.map(item => item.date)
      const values = data.data.map(item => item.value)
      
      chart.setOption({
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '投递数量',
            type: 'line',
            stack: 'Total',
            data: values,
            areaStyle: {
              opacity: 0.8,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgb(128, 255, 165)'
                },
                {
                  offset: 1,
                  color: 'rgb(1, 191, 236)'
                }
              ])
            },
            emphasis: {
              focus: 'series'
            },
            smooth: true
          }
        ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const fetchPlatformActivity = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/activity', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && activityChart.value) {
      const chart = echarts.init(activityChart.value)
      
      const dates = data.data.dates
      const values = data.data.activeUsers
      
      chart.setOption({
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '活跃用户数',
            type: 'line',
            stack: 'Total',
            data: values,
            areaStyle: {
              opacity: 0.8,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgb(255, 158, 68)'
                },
                {
                  offset: 1,
                  color: 'rgb(255, 204, 128)'
                }
              ])
            },
            emphasis: {
              focus: 'series'
            },
            smooth: true
          }
        ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const fetchUserGrowth = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/user-growth', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && growthChart.value) {
      const chart = echarts.init(growthChart.value)
      
      const dates = data.data.dates
      const values = data.data.newJobSeekers
      
      chart.setOption({
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: dates
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '新增用户数',
            type: 'line',
            stack: 'Total',
            data: values,
            areaStyle: {
              opacity: 0.8,
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgb(128, 100, 255)'
                },
                {
                  offset: 1,
                  color: 'rgb(173, 160, 255)'
                }
              ])
            },
            emphasis: {
              focus: 'series'
            },
            smooth: true
          }
        ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const fetchConversionRate = async () => {
  try {
    const token = localStorage.getItem('admin_token')
    if (!token) {
      router.push('/login')
      return
    }
    
    const response = await fetch('/api/statistics/conversion', {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'X-Access-Token': `Bearer ${token}`
      }
    })
    
    const data = await response.json()
    
    if (response.ok && data.code === 200 && conversionChart.value) {
      const chart = echarts.init(conversionChart.value)
      
      const categories = ['投递', '面试', '录用']
      const values = [100, data.data.interviewRate, data.data.hireRate]
      
      chart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        xAxis: {
          type: 'category',
          data: categories
        },
        yAxis: {
          type: 'value',
          axisLabel: {
            formatter: '{value}%'
          }
        },
        series: [
          {
            name: '转化率',
            type: 'bar',
            data: values,
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {
                  offset: 0,
                  color: 'rgb(255, 108, 108)'
                },
                {
                  offset: 1,
                  color: 'rgb(255, 170, 170)'
                }
              ])
            },
            label: {
              show: true,
              position: 'top',
              formatter: '{c}%'
            }
          }
        ]
      })
      
      window.addEventListener('resize', () => chart.resize())
    }
  } catch (error) {
  }
}

const initCharts = () => {
  fetchIndustryJobs()
  fetchJobPopularity()
  fetchDeliveryTrend()
  fetchPlatformActivity()
  fetchUserGrowth()
  fetchConversionRate()
}

onMounted(() => {
  fetchOverview()
  
  const observer = new MutationObserver((mutations) => {
    if (activeMenu.value === 'home') {
      setTimeout(() => {
        initCharts()
      }, 100)
    }
  })
  
  observer.observe(document.querySelector('.content-body'), {
    childList: true,
    subtree: true
  })
})
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100vw;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  margin: 0;
  padding: 0;
  overflow: hidden;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

/* 首页统计卡片样式 */
.home-content {
  padding: 20px;
}

.stats-cards {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  flex: 0 0 calc(20% - 16px);
  background: white;
  border-radius: 8px;
  padding: 24px 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e3f2fd;
}

.stat-icon-img {
  width: 36px;
  height: 36px;
  object-fit: contain;
}

.stat-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stat-card .stat-info h3 {
  margin: 0;
  font-size: 20px;
  color: #666;
  font-weight: 500;
  text-align: left;
}

.stat-card .stat-number {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  color: #333;
  text-align: left;
}

/* 图表容器样式 */
.charts-container {
  display: grid;
  grid-template-columns: 40% 60%;
  gap: 20px;
}

.chart-item {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-item.full-width {
  grid-column: 1 / -1;
}

.chart-item.small-size {
  width: 30%;
}

.chart-item.large-size {
  width: 60%;
}

.chart-item h3 {
  margin: 0 0 20px 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.chart {
  width: 100%;
  height: 400px;
}

/* 富文本编辑器样式 */
.rich-text-editor {
  width: 100%;
  height: 300px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  margin-top: 5px;
  box-sizing: border-box;
}

/* 富文本编辑器容器样式 */
.rich-text-editor .ql-container {
  font-size: 14px;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
}

/* 富文本编辑器内容框样式 */
.rich-text-editor .ql-editor {
  height: 100%;
  width: 100%;
  max-width: 100%;
  padding: 10px;
  overflow-y: auto;
  box-sizing: border-box;
}

/* 模态框遮罩层样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

/* 模态框内容样式 */
.modal-content {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  overflow-y: auto;
  border: 1px solid #ebeef5;
}

/* 意见反馈回复弹窗样式 */
.feedback-reply-modal {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  border: 1px solid #ebeef5;
}

/* 系统公告模态框特殊样式 */
.modal-content:has(.rich-text-editor) {
  max-width: 900px;
}

/* 模态框头部样式 */
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  border-bottom: 1px solid #ebeef5;
  background-color: #fafafa;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.1rem;
  color: #303133;
  font-weight: 500;
}

.close-btn {
  background: none;
  border: none;
  font-size: 1.4rem;
  color: #909399;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

/* 模态框内容区域样式 */
.modal-body {
  padding: 20px 24px;
}

.form-group {
  margin-bottom: 22px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.form-group .form-input,
.form-group .form-textarea,
.form-group select {
  display: block;
  width: 100%;
}

/* 特殊处理富文本编辑器的form-group */
.modal-content .form-group:has(.rich-text-editor) {
  margin-bottom: 22px;
  display: block;
  flex-direction: column;
  align-items: flex-start;
  flex-wrap: nowrap;
}

.modal-content .form-group:has(.rich-text-editor) label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  width: 100%;
  margin-right: 0;
}

.modal-content .form-group:has(.rich-text-editor) .rich-text-editor {
  width: 100%;
  margin-top: 8px;
}

.form-input {
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background-color: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.form-textarea {
  padding: 10px 14px;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background-color: #fff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  resize: vertical;
  font-family: inherit;
}

.form-input:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  background-color: #fff;
}

.form-input:hover {
  border-color: #c0c4cc;
}

/* 日期时间选择器特殊样式 */
input[type="datetime-local"] {
  cursor: pointer;
}

input[type="datetime-local"]::-webkit-calendar-picker-indicator {
  cursor: pointer;
  padding-right: 5px;
}

/* 富文本编辑器样式优化 */
.modal-content .rich-text-editor {
  width: 100%;
  min-height: 450px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  margin-top: 5px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 调整富文本编辑器工具栏样式 */
.modal-content .rich-text-editor .ql-toolbar {
  padding: 10px 12px;
  border-bottom: 1px solid #dcdfe6;
  background-color: #fafafa;
  border-top-left-radius: 4px;
  border-top-right-radius: 4px;
  width: 100%;
  box-sizing: border-box;
  flex-shrink: 0;
  margin: 0;
}

/* 富文本编辑器容器样式优化 */
.modal-content .rich-text-editor .ql-container {
  font-size: 14px;
  min-height: 400px;
  height: 400px;
  width: 100%;
  border-bottom-left-radius: 4px;
  border-bottom-right-radius: 4px;
  box-sizing: border-box;
  flex-grow: 1;
  margin: 0;
}

/* 富文本编辑器内容框样式优化 */
.rich-text-editor .ql-editor {
  min-height: 400px;
  height: 400px;
  width: 100%;
  max-width: 100%;
  padding: 12px;
  overflow-y: auto;
  line-height: 1.5;
  box-sizing: border-box;
  margin: 0;
}

/* 确保富文本编辑器所有元素宽度一致 */
.rich-text-editor .ql-toolbar,
.rich-text-editor .ql-container,
.rich-text-editor .ql-editor {
  width: 100%;
  box-sizing: border-box;
}

/* 确保QuillEditor内部元素正确排列 */
.rich-text-editor > * {
  display: block;
  width: 100%;
  box-sizing: border-box;
}

.rich-text-editor .ql-toolbar button {
  font-size: 13px;
  padding: 4px;
  width: 26px;
  height: 26px;
  margin-right: 2px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.rich-text-editor .ql-toolbar button:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

.rich-text-editor .ql-toolbar select {
  font-size: 13px;
  padding: 3px;
  height: 26px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  margin-right: 4px;
}

/* 调整富文本编辑器工具栏分隔线 */
.rich-text-editor .ql-toolbar .ql-separator {
  margin: 0 6px;
  background-color: #dcdfe6;
  height: 20px;
  width: 1px;
}

/* 模态框底部样式 */
.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding: 15px 24px;
  border-top: 1px solid #ebeef5;
  background-color: #fafafa;
  border-bottom-left-radius: 8px;
  border-bottom-right-radius: 8px;
}

.cancel-btn, .save-btn {
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
  font-weight: 500;
  min-width: 80px;
}

.cancel-btn {
  background-color: white;
  border-color: #dcdfe6;
  color: #606266;
}

.cancel-btn:hover {
  background-color: #f5f7fa;
  border-color: #c6e2ff;
  color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.2);
}

.save-btn {
  background-color: #409eff;
  border-color: #409eff;
  color: white;
}

.save-btn:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transform: translateY(-1px);
}

.save-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 6px rgba(64, 158, 255, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-content {
    max-width: 95%;
    min-height: 450px;
    margin: 10px;
  }
  
  .modal-body {
    padding: 15px 18px;
  }
  
  .modal-footer {
    padding: 12px 18px;
    flex-wrap: wrap;
  }
  
  .cancel-btn, .save-btn {
    padding: 8px 18px;
    font-size: 13px;
  }
  
  .rich-text-editor {
    height: 220px;
  }
  
  /* 富文本编辑器容器样式（平板尺寸） */
  .rich-text-editor .ql-container {
    min-height: 160px;
    height: 160px;
    width: 100%;
  }
  
  /* 富文本编辑器内容框样式（平板尺寸） */
  .rich-text-editor .ql-editor {
    min-height: 160px;
    height: 160px;
    width: 100%;
    max-width: 100%;
  }
}

/* 审核状态样式 */
.audit-status-pending {
  background-color: #FFB800;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: 500;
}

.audit-status-approved {
  background-color: #67C23A;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: 500;
}

.audit-status-rejected {
  background-color: #F56C6C;
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: 500;
}

@media (max-width: 480px) {
  .modal-header h3 {
    font-size: 1rem;
  }
  
  .form-group {
    margin-bottom: 18px;
  }
  
  .form-group label {
    font-size: 13px;
  }
  
  .form-input {
    padding: 8px 12px;
    font-size: 13px;
  }
  
  .rich-text-editor {
    height: 200px;
  }
  
  /* 富文本编辑器容器样式（手机尺寸） */
  .rich-text-editor .ql-container {
    min-height: 140px;
    height: 140px;
    width: 100%;
  }
  
  /* 富文本编辑器内容框样式（手机尺寸） */
  .rich-text-editor .ql-editor {
    min-height: 140px;
    height: 140px;
    width: 100%;
    max-width: 100%;
  }
}

/* 顶部导航栏样式 */
.top-navbar {
  height: 60px;
  background-color: #1976d2;
  color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  flex-shrink: 0;
}

.logo-img {
  height: 40px;
  width: auto;
  margin-right: 10px;
  border-radius: 8px;
}

.navbar-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 30px;
}

.logo-section {
  display: flex;
  align-items: center;
}

.logo-section h2 {
  margin: 0;
  font-size: 1.4rem;
  font-weight: 600;
  color: white;
}

.user-section {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info-dropdown {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 4px;
  transition: background-color 0.3s ease;
}

.user-info-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #ecf0f1;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.table-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.table-avatar:hover {
  transform: scale(1.1);
}

.table-avatar .avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.user-name {
  font-weight: 500;
  color: white;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  background-color: white;
  min-width: 120px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
  z-index: 1001;
  animation: dropdownFadeIn 0.3s ease;
}

@keyframes dropdownFadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-item {
  padding: 10px 15px;
  color: #2c3e50;
  cursor: pointer;
  transition: background-color 0.3s ease;
  font-size: 0.9rem;
}

.dropdown-item:hover {
  background-color: #f8f9fa;
  color: #3498db;
}

.dropdown-item:not(:last-child) {
  border-bottom: 1px solid #e9ecef;
}

.top-navbar .logout-btn {
  padding: 6px 12px;
  background-color: #e74c3c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.3s ease;
}

.top-navbar .logout-btn:hover {
  background-color: #c0392b;
}

/* 主体内容区域 */
.dashboard-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 侧边导航栏样式 */
.sidebar {
  width: 240px;
  background-color: #1f2937;
  color: white;
  flex-shrink: 0;
  overflow-y: auto;
}

.sidebar-menu {
  padding: 0;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  text-align: left;
}

.menu-item:hover {
  background-color: #374151;
}

.menu-item.active {
  background-color: #1976d2;
}

.menu-item.active .menu-arrow {
  display: none;
}

.menu-icon {
  margin-right: 12px;
  font-size: 1.1rem;
}

.icon-img {
  width: 20px;
  height: 20px;
  object-fit: contain;
}

.menu-text {
  flex: 1;
  font-size: 1.1rem;
  font-weight: 500;
}

.menu-arrow {
  width: 20px;
  height: 20px;
  background-image: url('/daohangjiantou.png');
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  transition: transform 0.3s ease;
}

.menu-arrow.rotated {
  transform: rotate(90deg);
}

.menu-item:hover .menu-arrow {
  color: #d1d5db;
}

/* 子菜单样式 */
.submenu {
  background-color: #374151;
  animation: submenuFadeIn 0.3s ease;
}

@keyframes submenuFadeIn {
  from {
    opacity: 0;
    max-height: 0;
  }
  to {
    opacity: 1;
    max-height: 200px;
  }
}

.submenu-item {
  padding: 10px 20px 10px 50px;
  cursor: pointer;
  font-size: 1rem;
  color: #d1d5db;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
  text-align: left;
}

.submenu-item:hover {
  background-color: #4b5563;
  color: white;
  border-left-color: #1976d2;
}

.submenu-item.active {
  background-color: #1976d2;
  color: white;
  border-left-color: #1976d2;
}



/* 主内容区域样式 - 右侧主要内容显示区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #fafafa;
  width: 100%;
  min-width: 0;
}

/* 内容头部样式 - 页面标题区域 */
.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  background-color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  border-bottom: 1px solid #e9ecef;
}

/* 内容标题样式 */
.content-header h1 {
  margin: 0;
  color: #1976d2;
  font-size: 1.5rem;
  font-weight: 600;
}



/* 内容主体区域样式 - 可滚动的内容区 */
.content-body {
  flex: 1;
  padding: 30px;
  overflow-y: auto;
}

/* 内容主体段落样式 */
.content-body p {
  color: #6c757d;
  font-size: 1.1rem;
  text-align: center;
  margin-top: 50px;
}

/* 管理员列表内容样式 */
.admin-list-content h2 {
  color: #2c3e50;
  font-size: 1.4rem;
  font-weight: 600;
  margin-bottom: 20px;
}

/* 搜索区域样式 */
.search-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 15px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.search-inputs {
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-select {
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.3s ease;
}

.search-select:focus {
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.25);
}

.search-input {
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.3s ease;
  width: 200px;
}

.search-input:focus {
  border-color: #1976d2;
  box-shadow: 0 0 0 2px rgba(25, 118, 210, 0.25);
}

.search-btn {
  padding: 8px 16px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.search-btn:hover {
  background-color: #1565c0;
}

.reset-btn {
  padding: 8px 16px;
  background-color: #6c757d;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.reset-btn:hover {
  background-color: #5a6268;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.add-btn {
  padding: 8px 16px;
  background-color: #28a745;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.add-btn:hover {
  background-color: #218838;
}

.batch-delete-btn {
  padding: 8px 16px;
  background-color: #dc3545;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.batch-delete-btn:hover {
  background-color: #c82333;
}

.loading-indicator {
  text-align: center;
  padding: 50px 0;
  color: #6c757d;
  font-size: 1.1rem;
}

.error-message {
  color: #dc3545;
  font-size: 12px;
  margin-top: 2px;
  margin-left: 95px;
  padding: 0;
  background-color: transparent;
  border: none;
  border-radius: 0;
  margin-bottom: 0;
  width: calc(100% - 95px);
  order: 1;
  flex-basis: 100%;
}

.admin-list-table-container {
  overflow-x: auto;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.admin-list-table {
  width: 100%;
  border-collapse: collapse;
}

.admin-list-table th,
.admin-list-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e9ecef;
}

.admin-list-table th {
  background-color: #f8f9fa;
  color: #495057;
  font-weight: 600;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.admin-list-table tr:hover {
  background-color: #f8f9fa;
}

.admin-list-table td {
  color: #212529;
  font-size: 0.95rem;
}

/* 复选框列样式 */
.checkbox-column {
  width: 40px;
  text-align: center;
}

.checkbox-column input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

/* 轮播图列表表格样式 */
.carousel-list-table-container {
  overflow-x: auto;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.carousel-list-table {
  width: 100%;
  border-collapse: collapse;
}

.carousel-list-table th,
.carousel-list-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e9ecef;
}

.carousel-list-table th {
  background-color: #f8f9fa;
  color: #495057;
  font-weight: 600;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.carousel-list-table tr:hover {
  background-color: #f8f9fa;
}

.carousel-list-table td {
  color: #212529;
  font-size: 0.95rem;
}

/* 状态标签样式 */
.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-active {
  background-color: #e8f5e9;
  color: #4caf50;
}

.status-inactive {
  background-color: #ffebee;
  color: #f44336;
}

/* 图片上传区域样式 */
.image-upload-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.image-preview-container {
  width: 100%;
  height: 150px;
  border: 2px dashed #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background-color: #f5f7fa;
}

.image-preview {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.image-placeholder {
  color: #909399;
  font-size: 0.9rem;
}

.image-upload-actions {
  display: flex;
  gap: 10px;
}

.image-upload-actions .upload-btn {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 14px;
  line-height: 20px;
  height: 36px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  white-space: nowrap;
  vertical-align: middle;
  min-width: 80px;
}

.image-upload-actions .upload-btn:hover {
  background-color: #66b1ff;
}

.image-upload-actions .remove-btn {
  padding: 8px 16px;
  background-color: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-size: 14px;
  line-height: 1.5;
  height: 36px;
}

.image-upload-actions .remove-btn:hover {
  background-color: #f78989;
}

/* 操作列样式 */
.action-column {
  width: 100px;
  text-align: center;
}

.edit-btn,
.delete-btn {
  padding: 6px 10px;
  border: none;
  border-radius: 4px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.edit-btn {
  background-color: #e0e0e0;
  color: #333333;
}

.edit-btn:hover {
  background-color: #bdbdbd;
}

.delete-btn {
  background-color: #ef5350;
  color: white;
}

.delete-btn:hover {
  background-color: #e53935;
}

/* 意见反馈操作按钮样式 */
.action-btn {
  padding: 6px 10px;
  border: none;
  border-radius: 4px;
  font-size: 0.9rem;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.reply-btn {
  background-color: #409eff;
  color: white;
}

.reply-btn:hover:not(:disabled) {
  background-color: #66b1ff;
}

.reply-btn:disabled {
  background-color: #a0cfff;
  cursor: not-allowed;
  opacity: 0.7;
}

.status-btn {
  background-color: #67c23a;
  color: white;
}

.status-btn:hover {
  background-color: #85ce61;
}

/* 状态选择框样式 */
.status-select {
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 0.9rem;
  cursor: pointer;
  background-color: white;
  color: #606266;
  transition: all 0.3s ease;
}

.status-select:hover {
  border-color: #c0c4cc;
}

.status-select:focus {
  outline: none;
  border-color: #409eff;
}

/* 状态标签样式 */
.status-tag {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 0.85rem;
  font-weight: 500;
}

.status-tag.completed {
  background-color: #f0f9eb;
  color: #67c23a;
}

/* 审核操作下拉列表样式 */
.audit-operation {
  display: inline-flex;
  align-items: center;
  margin-right: 5px;
}

.audit-select {
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 0.9rem;
  cursor: pointer;
  margin-left: 5px;
  background-color: white;
}

.audit-select:focus {
  outline: none;
  border-color: #409eff;
}

.btn-icon {
    font-size: 1.1rem;
}

/* 统一所有按钮图片尺寸 */
.btn-icon img {
    width: 16px;
    height: 16px;
    object-fit: contain;
}

/* 启用/禁用按钮样式 */
.enable-btn,
.disable-btn {
    padding: 6px 10px;
    border: none;
    border-radius: 4px;
    font-size: 0.9rem;
    cursor: pointer;
    transition: all 0.3s ease;
    margin-right: 5px;
}

.enable-btn {
    background-color: #4caf50;
    color: white;
}

.enable-btn:hover {
    background-color: #43a047;
}

.disable-btn {
    background-color: #ff9800;
    color: white;
}

.disable-btn:hover {
    background-color: #fb8c00;
}

/* 发布/下架按钮样式 */
.publish-btn,
.unpublish-btn {
    padding: 6px 10px;
    border: none;
    border-radius: 4px;
    font-size: 0.9rem;
    cursor: pointer;
    transition: all 0.3s ease;
    margin-right: 5px;
}

.publish-btn {
    background-color: #4caf50;
    color: white;
}

.publish-btn:hover {
    background-color: #43a047;
}

.unpublish-btn {
    background-color: #ff9800;
    color: white;
}

/* 审核操作按钮样式 */
.approve-btn,
.reject-btn,
.cancel-btn {
    padding: 6px 10px;
    border: none;
    border-radius: 4px;
    font-size: 0.9rem;
    cursor: pointer;
    transition: all 0.3s ease;
    margin-right: 5px;
}

.approve-btn {
    background-color: #4caf50;
    color: white;
}

.approve-btn:hover {
    background-color: #43a047;
}

.reject-btn {
    background-color: #ef5350;
    color: white;
}

.reject-btn:hover {
    background-color: #e53935;
}

/* 审核相关的取消按钮样式，覆盖模态框的cancel-btn样式 */
.cancel-btn {
    background-color: #e0e0e0;
    color: #333333;
}

.cancel-btn:hover {
    background-color: #bdbdbd;
}

.no-data {
  text-align: center;
  padding: 50px 0;
  color: #6c757d;
  font-size: 1.1rem;
}

/* 分页区域样式 */
.pagination-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 15px 0;
  border-top: 1px solid #e9ecef;
}

.pagination-info {
  color: #6c757d;
  font-size: 0.95rem;
}

.pagination-controls {
  display: flex;
  gap: 5px;
}

.page-btn {
  padding: 6px 12px;
  background-color: white;
  color: #1976d2;
  border: 1px solid #dee2e6;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  background-color: #e3f2fd;
  border-color: #1976d2;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 个人资料页面样式 */
.profile-content h2 {
  margin-bottom: 20px;
  font-size: 1.5rem;
  color: #333;
}

.profile-form {
  max-width: 600px;
}

.profile-avatar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.avatar-upload-container {
  position: relative;
  width: 80px;
  height: 80px;
}

.avatar-label {
  width: 80px;
  font-weight: 500;
  margin-right: 15px;
}

.profile-avatar .avatar-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
}

.avatar-upload-container:hover .avatar-upload-overlay {
  opacity: 1;
}

.upload-btn {
  color: white;
  font-size: 12px;
  cursor: pointer;
  text-align: center;
  padding: 5px 10px;
  border: 1px solid white;
  border-radius: 4px;
  background-color: transparent;
  transition: background-color 0.3s;
}

.upload-btn:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.form-group {
  margin-bottom: 15px;
  display: flex;
  flex-direction: row;
  align-items: center;
  flex-wrap: wrap;
}

.form-group label {
  width: 80px;
  font-weight: 500;
  margin-right: 15px;
}

.form-group label.required::before {
  content: "*";
  color: #dc3545;
  margin-right: 4px;
}

.profile-input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #000;
  border-radius: 4px;
  font-size: 14px;
  background-color: #fff;
}



.profile-input[readonly] {
  background-color: #f5f5f5;
  cursor: not-allowed;
}



.form-actions {
  margin-top: 30px;
  margin-left: 95px;
}

.save-btn {
  padding: 10px 20px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.save-btn:hover {
  background-color: #1565c0;
}

/* 图片预览弹窗样式 */
.image-preview-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.image-preview-content {
  position: relative;
  max-width: 90%;
  max-height: 90%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-image {
  max-width: 100%;
  max-height: 85vh;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

/* 简历预览模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 900px;
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  border-bottom: 1px solid #e0e0e0;
  background: #f5f5f5;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
  font-weight: 500;
}

.close-button {
  background: none;
  border: none;
  font-size: 28px;
  color: #666;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.3s;
}

.close-button:hover {
  color: #333;
}

.modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 0;
}

.resume-content-wrapper {
  padding: 30px;
  background-color: white;
}

.basic-info-section {
  display: flex;
  gap: 25px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eeeeee;
}

.photo-section {
  flex-shrink: 0;
}

.photo-display {
  display: flex;
}

.resume-photo {
  width: 120px;
  height: 155px;
  object-fit: cover;
  border: 2px solid #eeeeee;
}

.photo-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 120px;
  height: 155px;
  border: 2px dashed #d9d9d9;
  background-color: #fafafa;
}

.placeholder-icon {
  font-size: 40px;
  color: #d9d9d9;
}

.info-section {
  flex: 1;
}

.info-name {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-summary {
  font-size: 16px;
  color: #333;
  margin-bottom: 12px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-item {
  font-size: 16px;
  margin-bottom: 6px;
  color: #333;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
}

.resume-section {
  margin-bottom: 25px;
}

.resume-section:last-child {
  margin-bottom: 0;
}

.section-header-bar {
  height: 30px;
  background-color: #bde5f8;
  margin-bottom: 12px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-content {
  padding: 0 10px;
}

.section-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 15px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-time {
  color: #333;
  min-width: 200px;
  text-align: left;
}

.section-highlight {
  color: #00a0e9;
  width: 250px;
  text-align: left;
  margin-left: 150px;
}

.section-highlight:last-child {
  width: auto;
  margin-left: 10px;
  text-align: right;
}

.project-row .section-highlight {
  width: auto;
  margin-left: 412px;
  text-align: left;
}

.section-description {
  font-size: 15px;
  color: #333;
  line-height: 1.8;
  margin-bottom: 10px;
  font-family: "微软雅黑", "Microsoft YaHei", sans-serif;
}

.section-description:last-child {
  margin-bottom: 0;
}

.attachment-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  background-color: #f5f5f5;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.attachment-link:hover {
  background-color: #e8e8e8;
}

.attachment-icon {
  font-size: 24px;
}

.attachment-text {
  font-size: 15px;
  color: #333;
}

.attachment-empty {
  padding: 20px;
  color: #999;
}

/* 企业详情模态框样式 */
.company-modal {
  max-width: 800px;
}

.company-detail-content {
  padding: 20px;
}

.company-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.company-logo {
  width: 80px;
  height: 80px;
  margin-right: 20px;
}

.company-logo .logo-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 8px;
}

.company-info {
  flex: 1;
}

.company-name {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
}

.company-status {
  font-size: 14px;
  color: #666;
}

.company-details {
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  width: 120px;
  font-weight: 500;
  color: #666;
}

.detail-value {
  flex: 1;
  color: #333;
}

.company-description {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.block-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.block-text {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

/* 岗位详情模态框样式 */
.job-modal {
  max-width: 800px;
}

.job-detail-content {
  padding: 20px;
}

.job-header {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.job-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.job-salary {
  font-size: 20px;
  font-weight: bold;
  color: #ff6b6b;
  margin-bottom: 16px;
}

.job-basic-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #666;
  flex-wrap: wrap;
}

.job-description,
.job-requirements,
.job-company-info {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.company-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.company-item:last-child {
  border-bottom: none;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  padding: 15px 25px;
  border-top: 1px solid #e0e0e0;
  background: #f5f5f5;
}

.btn-secondary {
  background: #666;
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.btn-secondary:hover {
  background: #555;
}

.resume-link {
  color: #00a0e9;
  cursor: pointer;
  text-decoration: underline;
  transition: color 0.3s;
}

.resume-link:hover {
  color: #0080c0;
}

.link-text {
  color: #00a0e9;
  cursor: pointer;
  text-decoration: underline;
  transition: color 0.3s;
}

.link-text:hover {
  color: #0080c0;
}

</style>