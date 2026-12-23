<template>
  <div class="company-dashboard">
    <!-- 顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-content">
        <div class="logo-section">
          <img src="/logo.png" alt="灵犀智聘" class="logo-img">
          <h2>灵犀智聘企业管理后台</h2>
        </div>
        <div class="user-section">
          <div class="user-info-dropdown" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
            <div class="user-avatar">
              <img :src="profileForm.logo || '/gstouxiang.png'" alt="企业用户头像" class="avatar-img">
            </div>
            <span class="user-name">企业用户</span>
            <div v-if="showDropdown" class="dropdown-menu">
              <div class="dropdown-item" @click="switchMenu('profile')">企业资料</div>
              <div class="dropdown-item" @click="switchMenu('change-password')">修改密码</div>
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
          <div class="menu-item" data-key="job" @click="toggleSubMenu('job')">
            <div class="menu-icon"><img src="/yonghugaunli.png" alt="职位管理" class="icon-img"></div>
            <span class="menu-text">职位管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.job }"></div>
          </div>
          <div v-if="expandedMenus.job" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'job-list' }" data-key="job-list" @click="switchSubMenu('job-list')">职位列表</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'job-publish' }" data-key="job-publish" @click="switchSubMenu('job-publish')">发布职位</div>
          </div>
          <div class="menu-item" data-key="resume" @click="toggleSubMenu('resume')">
            <div class="menu-icon"><img src="/xinxiguanli.png" alt="简历管理" class="icon-img"></div>
            <span class="menu-text">简历管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.resume }"></div>
          </div>
          <div v-if="expandedMenus.resume" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'resume-analytics' }" data-key="resume-analytics" @click="switchSubMenu('resume-analytics')">简历统计</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'resume-list' }" data-key="resume-list" @click="switchSubMenu('resume-list')">智能筛选</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'resume-filter' }" data-key="resume-filter" @click="switchSubMenu('resume-filter')">简历复筛</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'talent-pool' }" data-key="talent-pool" @click="switchSubMenu('talent-pool')">英才智库</div>
          </div>
          <div class="menu-item" data-key="interview" @click="toggleSubMenu('interview')">
            <div class="menu-icon"><img src="/mianshi.png" alt="面试管理" class="icon-img"></div>
            <span class="menu-text">面试管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.interview }"></div>
          </div>
          <div v-if="expandedMenus.interview" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'interview-schedule' }" data-key="interview-schedule" @click="switchSubMenu('interview-schedule')">面试安排</div>
            <div class="submenu-item" :class="{ active: activeSubMenu === 'interview-records' }" data-key="interview-records" @click="switchSubMenu('interview-records')">面试记录</div>
          </div>
          <div class="menu-item" data-key="message" @click="toggleSubMenu('message')">
            <div class="menu-icon"><img src="/xiaoxi.png" alt="消息管理" class="icon-img"></div>
            <span class="menu-text">消息管理</span>
            <div class="menu-arrow" :class="{ rotated: expandedMenus.message }"></div>
          </div>
          <div v-if="expandedMenus.message" class="submenu">
            <div class="submenu-item" :class="{ active: activeSubMenu === 'message-list' }" data-key="message-list" @click="switchSubMenu('message-list')">消息列表</div>
          </div>
        </div>
      </div>

      <!-- 主内容区域 -->
      <div class="main-content">
        <div class="content-header">
          <h1>{{ pageTitle }}</h1>
        </div>
        
        <div class="content-body">
          <!-- 首页内容 -->
          <div v-if="activeMenu === 'home'" class="home-content">
            <div class="stats-cards">
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/zaizhaogangwei.png" alt="在招岗位" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>在招岗位数量</h3>
                  <p class="stat-number">{{ companyOverview.jobCount || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/gangweitoudi.png" alt="岗位投递" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>岗位投递数量</h3>
                  <p class="stat-number">{{ companyOverview.deliveryCount || 0 }}</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/mianshitongguolv.png" alt="面试通过率" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>面试通过率</h3>
                  <p class="stat-number">{{ interviewPassRate || 0 }}%</p>
                </div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">
                  <img src="/pingjunzhaopinzhouqi.png" alt="平均招聘周期" class="stat-icon-img">
                </div>
                <div class="stat-info">
                  <h3>平均招聘周期</h3>
                  <p class="stat-number">{{ avgRecruitmentCycle || 0 }}天</p>
                </div>
              </div>
            </div>

            <div class="charts-container">
              <div class="chart-item">
                <h3>岗位投递热度</h3>
                <div ref="popularityChart" class="chart"></div>
              </div>
              <div class="chart-item">
                <h3>近一个月投递走势</h3>
                <div ref="trendChart" class="chart"></div>
              </div>
            </div>

            <div class="charts-row">
              <div class="chart-item half-width">
                <h3>招聘漏斗</h3>
                <div ref="funnelChart" class="chart"></div>
              </div>
              <div class="chart-item half-width">
                <h3>简历匹配率</h3>
                <div ref="matchRateChart" class="chart"></div>
              </div>
            </div>

            <div class="charts-row">
              <div class="chart-item full-width">
                <h3>招聘转化趋势</h3>
                <div ref="conversionChart" class="chart"></div>
              </div>
            </div>
          </div>
          
          <!-- 企业资料内容 -->
          <div v-else-if="activeMenu === 'profile'" class="profile-content">
            <h2>企业资料</h2>
            <div class="profile-form">
              <div class="profile-avatar">
                <div class="avatar-label">企业LOGO</div>
                <div class="avatar-upload-container">
                  <img :src="profileForm.logo || '/gstouxiang.png'" alt="企业头像" class="avatar-img">
                  <div class="avatar-upload-overlay">
                    <input type="file" id="logo-upload" accept="image/*" @change="handleLogoUpload" style="display: none;">
                    <label for="logo-upload" class="upload-btn">更换LOGO</label>
                  </div>
                </div>
              </div>
              <div class="form-group">
                <label for="companyName">企业名称</label>
                <input type="text" id="companyName" v-model="profileForm.companyName" readonly class="profile-input">
              </div>
              <div class="form-group">
                <label for="username">用户名</label>
                <input type="text" id="username" v-model="profileForm.username" readonly class="profile-input">
              </div>
              <div class="form-group">
                <label for="industry">行业</label>
                <select id="industry" v-model="profileForm.industry" class="profile-input">
                  <option v-for="item in dropdownOptions.industries" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="scale">规模</label>
                <select id="scale" v-model="profileForm.scale" class="profile-input">
                  <option v-for="item in dropdownOptions.scales" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="financingStage">融资阶段</label>
                <select id="financingStage" v-model="profileForm.financingStage" class="profile-input">
                  <option v-for="item in dropdownOptions.financingStages" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="city">城市</label>
                <select id="city" v-model="profileForm.city" class="profile-input">
                  <option v-for="item in dropdownOptions.cities" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="address">地址</label>
                <input type="text" id="address" v-model="profileForm.address" class="profile-input">
              </div>
              <div class="form-group">
                <label for="phone">联系电话</label>
                <input type="text" id="phone" v-model="profileForm.phone" class="profile-input">
              </div>
              <div class="form-group">
                <label for="email">邮箱</label>
                <input type="text" id="email" v-model="profileForm.email" class="profile-input">
              </div>
              <div class="form-group">
                <label for="description">企业简介</label>
                <textarea id="description" v-model="profileForm.description" class="profile-input profile-textarea"></textarea>
              </div>
              <div class="form-actions">
                <button @click="saveProfile" class="save-btn">保存</button>
              </div>
            </div>
          </div>
          
          <!-- 修改密码内容 -->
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
          
          <!-- 职位列表内容 -->
          <div v-else-if="activeSubMenu === 'job-list'" class="job-list-content">
            <!-- 搜索区域 -->
            <div class="search-section">
              <div class="search-inputs">
                <select v-model="jobSearchType" class="search-select">
                  <option value="title">职位名称</option>
                  <option value="category">职位类别</option>
                  <option value="workCity">工作城市</option>
                </select>
                <input 
                  type="text" 
                  v-model="jobSearchKeyword" 
                  placeholder="请输入搜索关键词" 
                  class="search-input"
                  @keyup.enter="handleJobSearch"
                >
                <button @click="handleJobSearch" class="search-btn">搜索</button>
                <button @click="handleJobReset" class="reset-btn">重置</button>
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
                    <th>ID</th>
                    <th>职位名称</th>
                    <th>职位类别</th>
                    <th>薪资范围</th>
                    <th>工作城市</th>
                    <th>工作经验</th>
                    <th>学历要求</th>
                    <th>工作性质</th>
                    <th>发布时间</th>
                    <th>状态</th>
                    <th class="action-column">操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="job in jobList" :key="job.id">
                    <td>{{ job.id }}</td>
                    <td>{{ job.title }}</td>
                    <td>{{ job.category }}</td>
                    <td>{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</td>
                    <td>{{ job.workCity }}</td>
                    <td>{{ formatExperience(job.experienceRequired) }}</td>
                    <td>{{ job.educationRequired }}</td>
                    <td>{{ job.workType }}</td>
                    <td>{{ formatDateTime(job.publishTime) }}</td>
                    <td>{{ formatJobStatus(job.status) }}</td>
                    <td class="action-column">
                      <button @click="handleJobEdit(job.id)" class="edit-btn">
                        <span class="btn-icon"><img src="/bianji.png" alt="编辑" style="width: 16px; height: 16px;" /></span>
                      </button>
                      <button @click="handleJobDelete(job.id)" class="delete-btn">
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
          
          <!-- 发布职位内容 -->
          <div v-else-if="activeSubMenu === 'job-publish'" class="job-publish-content">
            <div class="profile-form">
              <div class="form-group">
                <label for="jobTitle" class="required">职位名称</label>
                <input type="text" id="jobTitle" v-model="jobForm.title" class="profile-input" placeholder="请输入职位名称">
              </div>
              <div class="form-group">
                <label for="jobCategory" class="required">职位类别</label>
                <select id="jobCategory" v-model="jobForm.category" class="profile-input">
                  <option value="">请选择职位类别</option>
                  <option value="技术">技术</option>
                  <option value="产品">产品</option>
                  <option value="设计">设计</option>
                  <option value="运营">运营</option>
                  <option value="市场">市场</option>
                  <option value="销售">销售</option>
                  <option value="人事">人事</option>
                  <option value="财务">财务</option>
                  <option value="行政">行政</option>
                </select>
              </div>
              <div class="form-group">
                <label for="workCity" class="required">工作城市</label>
                <select id="workCity" v-model="jobForm.workCity" class="profile-input">
                  <option value="">请选择工作城市</option>
                  <option v-for="item in dropdownOptions.cities" :key="item.value" :value="item.value">{{ item.label }}</option>
                </select>
              </div>
              <div class="form-group">
                <label for="salaryMin" class="required">最低薪资</label>
                <input type="number" id="salaryMin" v-model="jobForm.salaryMin" class="profile-input" placeholder="请输入最低薪资">
              </div>
              <div class="form-group">
                <label for="salaryMax" class="required">最高薪资</label>
                <input type="number" id="salaryMax" v-model="jobForm.salaryMax" class="profile-input" placeholder="请输入最高薪资">
              </div>
              <div class="form-group">
                <label for="salaryUnit">薪资单位</label>
                <select id="salaryUnit" v-model="jobForm.salaryUnit" class="profile-input">
                  <option value="元/月">元/月</option>
                  <option value="元/年">元/年</option>
                  <option value="万/月">万/月</option>
                  <option value="万/年">万/年</option>
                </select>
              </div>
              <div class="form-group">
                <label for="experienceRequired">工作经验</label>
                <select id="experienceRequired" v-model="jobForm.experienceRequired" class="profile-input">
                  <option value="">不限</option>
                  <option value="应届生">应届生</option>
                  <option value="1年以下">1年以下</option>
                  <option value="1-3年">1-3年</option>
                  <option value="3-5年">3-5年</option>
                  <option value="5-10年">5-10年</option>
                  <option value="10年以上">10年以上</option>
                </select>
              </div>
              <div class="form-group">
                <label for="educationRequired">学历要求</label>
                <select id="educationRequired" v-model="jobForm.educationRequired" class="profile-input">
                  <option value="">不限</option>
                  <option value="大专">大专</option>
                  <option value="本科">本科</option>
                  <option value="硕士">硕士</option>
                  <option value="博士">博士</option>
                </select>
              </div>
              <div class="form-group">
                <label for="workType">工作性质</label>
                <select id="workType" v-model="jobForm.workType" class="profile-input">
                  <option value="全职">全职</option>
                  <option value="兼职">兼职</option>
                  <option value="实习">实习</option>
                  <option value="外包">外包</option>
                </select>
              </div>
              <div class="form-group">
                <label for="jobDescription" class="required">职位描述</label>
                <textarea 
                  id="jobDescription" 
                  v-model="jobForm.description" 
                  class="profile-textarea" 
                  placeholder="请输入职位描述，包括岗位职责、工作内容等"
                ></textarea>
              </div>
              <div class="form-group">
                <label for="jobRequirements" class="required">任职要求</label>
                <textarea 
                  id="jobRequirements" 
                  v-model="jobForm.requirements" 
                  class="profile-textarea" 
                  placeholder="请输入任职要求，包括技能要求、经验要求等"
                ></textarea>
              </div>
              <div class="form-actions">
                <button class="save-btn" @click="handlePublishJob">发布职位</button>
                <button class="cancel-btn" @click="handleCancelPublish">取消</button>
              </div>
            </div>
          </div>
          
          <!-- 智能筛选内容 -->
          <div v-else-if="activeSubMenu === 'resume-list'" class="resume-list-content">
            <div v-if="jobResumeLoading" class="loading">加载中...</div>
            <div v-else-if="jobResumeErrorMessage" class="error-message">{{ jobResumeErrorMessage }}</div>
            <div v-else-if="jobResumeList.length === 0" class="no-data">
              <p>暂无简历数据</p>
            </div>
            <div v-else class="job-resume-container">
              <div v-for="job in jobResumeList" :key="job.positionId" class="job-resume-item">
                <div class="job-header" @click="toggleJobExpansion(job.positionId)">
                  <div class="job-info">
                    <h3>{{ job.title }}</h3>
                    <div class="job-details">
                      <span class="job-detail-item">{{ job.category }}</span>
                      <span class="job-detail-item">{{ job.workCity }}</span>
                      <span class="job-detail-item">{{ formatSalary(job.salaryMin, job.salaryMax, job.salaryUnit) }}</span>
                      <span class="job-detail-item">{{ job.experienceRequired }}</span>
                      <span class="job-detail-item">{{ job.educationRequired }}</span>
                      <span class="job-detail-item">{{ job.workType }}</span>
                      <span class="job-detail-item delivery-count">投递数：{{ job.deliveryCount }}</span>
                    </div>
                  </div>
                  <div class="job-actions">
                    <button 
                      v-if="expandedJobs[job.positionId]" 
                      @click.stop="openMatchWeightModal(job.positionId)" 
                      class="match-sort-btn"
                    >
                      {{ job.matchSorted ? '重新配置权重' : '按匹配度排序' }}
                    </button>
                    <div class="expand-icon" :class="{ expanded: expandedJobs[job.positionId] }">
                      <span class="arrow"></span>
                    </div>
                  </div>
                </div>
                
                <div v-if="expandedJobs[job.positionId]" class="delivery-records">
                  <div v-if="job.deliveryRecords && job.deliveryRecords.length > 0">
                    <table class="delivery-table">
                      <thead>
                        <tr>
                          <th>姓名</th>
                          <th>学历</th>
                          <th>专业</th>
                          <th>简历</th>
                          <th>投递时间</th>
                          <th>状态</th>
                          <th v-if="job.matchSorted">匹配度</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="record in job.deliveryRecords" :key="record.id">
                          <td>{{ record.jobSeeker?.realName || '-' }}</td>
                          <td>{{ record.resume?.education || '-' }}</td>
                          <td>{{ record.resume?.major || '-' }}</td>
                          <td class="resume-link" @click="viewResume(record)">查看简历</td>
                          <td>{{ formatDateTime(record.deliveryTime) }}</td>
                          <td>{{ formatDeliveryStatus(record.status) }}</td>
                          <td v-if="job.matchSorted" class="match-score-cell">
                            <span class="match-score" :class="getMatchScoreClass(record.matchScore)">
                              {{ record.matchScore !== null && record.matchScore !== undefined ? record.matchScore.toFixed(2) : '-' }}
                            </span>
                            <div v-if="record.matchReason" class="match-reason">{{ record.matchReason }}</div>
                          </td>
                          <td class="operation-cell">
                            <button class="btn-interested" @click="handleInterested(record)">感兴趣</button>
                            <button class="btn-suitable" @click="handleSuitable(record)">合适</button>
                            <button class="btn-unsuitable" @click="handleUnsuitable(record)">不合适</button>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="no-delivery-records">
                    <p>该岗位暂无投递记录</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 简历统计内容 -->
          <div v-else-if="activeSubMenu === 'resume-analytics'" class="resume-analytics-content">
            <div v-if="resumeAnalyticsLoading" class="loading">加载中...</div>
            <div v-else-if="resumeAnalyticsErrorMessage" class="error-message">{{ resumeAnalyticsErrorMessage }}</div>
            <div v-else>
              <div class="analytics-cards">
                <div class="analytics-card">
                  <div class="card-icon">
                    <img src="/zaizhaogangwei.png" alt="岗位总数" class="card-icon-img">
                  </div>
                  <div class="card-content">
                    <div class="card-label">岗位总数</div>
                    <div class="card-value">{{ resumeAnalyticsData.totalJobs }}</div>
                  </div>
                </div>
                <div class="analytics-card">
                  <div class="card-icon">
                    <img src="/gangweitoudi.png" alt="投递总数" class="card-icon-img">
                  </div>
                  <div class="card-content">
                    <div class="card-label">投递总数</div>
                    <div class="card-value">{{ resumeAnalyticsData.totalDeliveries }}</div>
                  </div>
                </div>
              </div>
              
              <div class="all-deliveries-section">
                <h3>所有投递简历</h3>
                <div v-if="allDeliveries.length === 0" class="no-data">
                  <p>暂无投递简历</p>
                </div>
                <div v-else class="deliveries-table-container">
                  <table class="deliveries-table">
                    <thead>
                      <tr>
                        <th>岗位名称</th>
                        <th>求职者姓名</th>
                        <th>投递时间</th>
                        <th>状态</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="delivery in allDeliveries" :key="delivery.id">
                        <td>{{ delivery.jobTitle }}</td>
                        <td>{{ delivery.jobSeekerName }}</td>
                        <td>{{ formatDateTime(delivery.deliveryTime) }}</td>
                        <td>
                          <span :class="getStatusClass(delivery.status)">
                            {{ formatDeliveryStatus(delivery.status) }}
                          </span>
                        </td>
                      </tr>
                    </tbody>
                  </table>
                  
                  <div v-if="allDeliveries.length > 0" class="pagination-section">
                    <div class="pagination-info">
                      <span>共 {{ totalResumeAnalytics }} 条记录，第 {{ resumeAnalyticsCurrentPage }}/{{ Math.ceil(totalResumeAnalytics/resumeAnalyticsPageSize) }} 页</span>
                    </div>
                    <div class="pagination-controls">
                      <button 
                        @click="handleResumeAnalyticsPageChange(1)" 
                        :disabled="resumeAnalyticsCurrentPage === 1"
                        class="page-btn"
                      >
                        首页
                      </button>
                      <button 
                        @click="handleResumeAnalyticsPageChange(resumeAnalyticsCurrentPage - 1)" 
                        :disabled="resumeAnalyticsCurrentPage === 1"
                        class="page-btn"
                      >
                        上一页
                      </button>
                      <button 
                        @click="handleResumeAnalyticsPageChange(resumeAnalyticsCurrentPage + 1)" 
                        :disabled="resumeAnalyticsCurrentPage === Math.ceil(totalResumeAnalytics/resumeAnalyticsPageSize)"
                        class="page-btn"
                      >
                        下一页
                      </button>
                      <button 
                        @click="handleResumeAnalyticsPageChange(Math.ceil(totalResumeAnalytics/resumeAnalyticsPageSize))" 
                        :disabled="resumeAnalyticsCurrentPage === Math.ceil(totalResumeAnalytics/resumeAnalyticsPageSize)"
                        class="page-btn"
                      >
                        末页
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 简历复筛内容 -->
          <div v-else-if="activeSubMenu === 'resume-filter'" class="resume-filter-content">
            <div v-if="passedScreeningLoading" class="loading">加载中...</div>
            <div v-else-if="passedScreeningErrorMessage" class="error-message">{{ passedScreeningErrorMessage }}</div>
            <div v-else-if="passedInitialScreening.length === 0" class="no-data">
              <p>暂无通过初筛的简历</p>
              <p class="no-data-hint">请在智能筛选中配置权重并选择显示条数</p>
            </div>
            <div v-else class="job-resume-container">
              <div v-for="job in groupedPassedScreening" :key="job.positionId" class="job-resume-item">
                <div class="job-header" @click="toggleJobExpansion(job.positionId)">
                  <div class="job-info">
                    <h3>{{ job.jobTitle }}</h3>
                    <div class="job-details">
                      <span class="job-detail-item">投递数：{{ job.deliveryRecords.length }}</span>
                    </div>
                  </div>
                  <div class="job-actions">
                    <div class="expand-icon" :class="{ expanded: expandedJobs[job.positionId] }">
                      <span class="arrow"></span>
                    </div>
                  </div>
                </div>
                
                <div v-if="expandedJobs[job.positionId]" class="delivery-records">
                  <div v-if="job.deliveryRecords && job.deliveryRecords.length > 0">
                    <table class="delivery-table">
                      <thead>
                        <tr>
                          <th>姓名</th>
                          <th>学历</th>
                          <th>专业</th>
                          <th>简历</th>
                          <th>投递时间</th>
                          <th>状态</th>
                          <th>匹配度</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="record in job.deliveryRecords" :key="record.id">
                          <td>{{ record.jobSeekerName || '-' }}</td>
                          <td>{{ record.education || '-' }}</td>
                          <td>{{ record.major || '-' }}</td>
                          <td class="resume-link" @click="viewResume(record)">查看简历</td>
                          <td>{{ formatDateTime(record.deliveryTime) }}</td>
                          <td>
                            <span :class="['status-badge', getStatusClass(record.status)]">
                              {{ formatDeliveryStatus(record.status) }}
                            </span>
                          </td>
                          <td class="match-score-cell">
                            <span class="match-score" :class="getMatchScoreClass(record.matchScore)">
                              {{ record.matchScore !== null && record.matchScore !== undefined ? record.matchScore.toFixed(2) : '-' }}
                            </span>
                          </td>
                          <td class="operation-cell">
                            <button 
                              v-if="record.status === 2" 
                              class="btn-interested" 
                              @click="handleInterviewing(record)"
                            >
                              面试中
                            </button>
                            <button 
                              v-if="record.status === 2" 
                              class="btn-unsuitable" 
                              @click="handleUnsuitable(record)"
                            >
                              不合适
                            </button>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="no-delivery-records">
                    <p>该岗位暂无通过初筛的简历</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 面试安排内容 -->
          <div v-else-if="activeSubMenu === 'interview-schedule'" class="interview-schedule-content">
            <div v-if="interviewingLoading" class="loading">加载中...</div>
            <div v-else-if="interviewingErrorMessage" class="error-message">{{ interviewingErrorMessage }}</div>
            <div v-else-if="interviewingRecords.length === 0" class="no-data">
              <p>暂无面试中的简历</p>
            </div>
            <div v-else class="job-resume-container">
              <div v-for="job in interviewingRecords" :key="job.positionId" class="job-resume-item">
                <div class="job-header" @click="toggleJobExpansion(job.positionId)">
                  <div class="job-info">
                    <h3>{{ job.jobTitle }}</h3>
                    <div class="job-details">
                      <span class="job-detail-item">投递数：{{ job.deliveryRecords.length }}</span>
                    </div>
                  </div>
                  <div class="job-actions">
                    <div class="expand-icon" :class="{ expanded: expandedJobs[job.positionId] }">
                      <span class="arrow"></span>
                    </div>
                  </div>
                </div>
                
                <div v-if="expandedJobs[job.positionId]" class="delivery-records">
                  <div v-if="job.deliveryRecords && job.deliveryRecords.length > 0">
                    <table class="delivery-table">
                      <thead>
                        <tr>
                          <th>姓名</th>
                          <th>学历</th>
                          <th>专业</th>
                          <th>简历</th>
                          <th>投递时间</th>
                          <th>状态</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="record in job.deliveryRecords" :key="record.id">
                          <td>{{ record.jobSeekerName || '-' }}</td>
                          <td>{{ record.education || '-' }}</td>
                          <td>{{ record.major || '-' }}</td>
                          <td class="resume-link" @click="viewResume(record)">查看简历</td>
                          <td>{{ formatDateTime(record.deliveryTime) }}</td>
                          <td>
                            <span :class="['status-badge', getStatusClass(record.status)]">
                              {{ formatDeliveryStatus(record.status) }}
                            </span>
                          </td>
                          <td class="operation-cell">
                            <button 
                              v-if="record.status === 3" 
                              class="btn-interested" 
                              @click="handleHired(record)"
                            >
                              已录用
                            </button>
                            <button 
                              v-if="record.status === 3" 
                              class="btn-unsuitable" 
                              @click="handleUnsuitable(record)"
                            >
                              不合适
                            </button>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="no-delivery-records">
                    <p>该岗位暂无面试中的简历</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 英才智库内容 -->
          <div v-else-if="activeSubMenu === 'talent-pool'" class="talent-pool-content">
            <div v-if="interestedResumes.length === 0" class="no-data">
              <p>暂无被标记为感兴趣的简历</p>
              <p class="no-data-hint">请在智能筛选中标记感兴趣的简历</p>
            </div>
            <div v-else class="job-resume-container">
              <div v-for="job in groupedInterestedResumes" :key="job.positionId" class="job-resume-item">
                <div class="job-header" @click="toggleJobExpansion(job.positionId)">
                  <div class="job-info">
                    <h3>{{ job.jobTitle }}</h3>
                    <div class="job-details">
                      <span class="job-detail-item">感兴趣数：{{ job.deliveryRecords.length }}</span>
                    </div>
                  </div>
                  <div class="job-actions">
                    <div class="expand-icon" :class="{ expanded: expandedJobs[job.positionId] }">
                      <span class="arrow"></span>
                    </div>
                  </div>
                </div>
                
                <div v-if="expandedJobs[job.positionId]" class="delivery-records">
                  <div v-if="job.deliveryRecords && job.deliveryRecords.length > 0">
                    <table class="delivery-table">
                      <thead>
                        <tr>
                          <th>姓名</th>
                          <th>学历</th>
                          <th>专业</th>
                          <th>简历</th>
                          <th>投递时间</th>
                          <th>状态</th>
                          <th>匹配度</th>
                          <th>操作</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="record in job.deliveryRecords" :key="record.id">
                          <td>{{ record.jobSeekerName || '-' }}</td>
                          <td>{{ record.education || '-' }}</td>
                          <td>{{ record.major || '-' }}</td>
                          <td class="resume-link" @click="viewResume(record)">查看简历</td>
                          <td>{{ formatDateTime(record.deliveryTime) }}</td>
                          <td>
                            <span :class="['status-badge', getStatusClass(record.status)]">
                              {{ formatDeliveryStatus(record.status) }}
                            </span>
                          </td>
                          <td class="match-score-cell">
                            <span class="match-score" :class="getMatchScoreClass(record.matchScore)">
                              {{ record.matchScore !== null && record.matchScore !== undefined ? record.matchScore.toFixed(2) : '-' }}
                            </span>
                          </td>
                          <td class="operation-cell">
                            <button 
                              v-if="record.status === 1" 
                              class="btn-interested" 
                              @click="handleSuitableFromTalentPool(record)"
                            >
                              合适
                            </button>
                            <button 
                              v-if="record.status === 1" 
                              class="btn-unsuitable" 
                              @click="handleUnsuitableFromTalentPool(record)"
                            >
                              不合适
                            </button>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="no-delivery-records">
                    <p>该岗位暂无感兴趣的简历</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 面试记录内容 -->
          <div v-else-if="activeSubMenu === 'interview-records'" class="interview-records-content">
            <div v-if="hiredLoading" class="loading">加载中...</div>
            <div v-else-if="hiredErrorMessage" class="error-message">{{ hiredErrorMessage }}</div>
            <div v-else-if="hiredRecords.length === 0" class="no-data">
              <p>暂无已录用的简历</p>
            </div>
            <div v-else class="job-resume-container">
              <div v-for="job in hiredRecords" :key="job.positionId" class="job-resume-item">
                <div class="job-header" @click="toggleJobExpansion(job.positionId)">
                  <div class="job-info">
                    <h3>{{ job.jobTitle }}</h3>
                    <div class="job-details">
                      <span class="job-detail-item">投递数：{{ job.deliveryRecords.length }}</span>
                    </div>
                  </div>
                  <div class="job-actions">
                    <div class="expand-icon" :class="{ expanded: expandedJobs[job.positionId] }">
                      <span class="arrow"></span>
                    </div>
                  </div>
                </div>
                
                <div v-if="expandedJobs[job.positionId]" class="delivery-records">
                  <div v-if="job.deliveryRecords && job.deliveryRecords.length > 0">
                    <table class="delivery-table">
                      <thead>
                        <tr>
                          <th>姓名</th>
                          <th>学历</th>
                          <th>专业</th>
                          <th>简历</th>
                          <th>投递时间</th>
                          <th>状态</th>
                        </tr>
                      </thead>
                      <tbody>
                        <tr v-for="record in job.deliveryRecords" :key="record.id">
                          <td>{{ record.jobSeekerName || '-' }}</td>
                          <td>{{ record.education || '-' }}</td>
                          <td>{{ record.major || '-' }}</td>
                          <td class="resume-link" @click="viewResume(record)">查看简历</td>
                          <td>{{ formatDateTime(record.deliveryTime) }}</td>
                          <td>
                            <span :class="['status-badge', getStatusClass(record.status)]">
                              {{ formatDeliveryStatus(record.status) }}
                            </span>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                  <div v-else class="no-delivery-records">
                    <p>该岗位暂无已录用的简历</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 消息列表内容 -->
          <div v-else-if="activeSubMenu === 'message-list'" class="message-list-content">
            <div v-if="chatListLoading" class="loading-indicator">
              <p>正在加载消息列表...</p>
            </div>
            <div v-else-if="chatListError" class="error-message">
              {{ chatListError }}
            </div>
            <div v-else class="message-list-container">
              <div v-if="chatList.length === 0" class="no-data">
                <p>暂无消息</p>
              </div>
              <div v-else class="message-list">
                <div 
                  v-for="chat in chatList" 
                  :key="chat.userId" 
                  class="message-item"
                  @click="openChat(chat)"
                >
                  <div class="message-avatar">
                    <img :src="chat.avatar || '/gstouxiang.png'" alt="头像">
                  </div>
                  <div class="message-info">
                    <div class="message-header">
                      <span class="message-name">{{ chat.name }}</span>
                      <div class="message-header-right">
                        <span class="message-time">{{ formatChatTime(chat.lastMessageTime) }}</span>
                        <div v-if="chat.unreadCount > 0" class="message-badge">
                          {{ chat.unreadCount }}
                        </div>
                      </div>
                    </div>
                    <div class="message-preview">{{ chat.lastMessage }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 聊天弹窗 -->
    <div v-if="chatModalVisible" class="chat-modal-overlay" @click="closeChatModal">
      <div class="chat-modal" @click.stop>
        <div class="chat-modal-header">
          <div class="chat-modal-title">
            <img :src="currentChat?.avatar || '/gstouxiang.png'" class="chat-company-logo">
            <span>{{ currentChat?.name || '求职者' }}</span>
          </div>
          <button class="chat-modal-close" @click="closeChatModal">×</button>
        </div>
        <div class="chat-modal-body">
          <div v-if="chatMessages.length === 0" class="chat-empty">
            <div class="chat-empty-icon">💬</div>
            <p>开始与{{ currentChat?.name || '求职者' }}沟通吧</p>
          </div>
          <div v-else class="chat-messages" ref="chatMessagesRef">
            <div v-for="(message, index) in chatMessages" :key="index" class="message-item" :class="{ 'message-sent': isSentByMe(message), 'message-received': !isSentByMe(message) }">
              <div class="message-avatar">
                <img :src="isSentByMe(message) ? (profileForm.logo || '/gstouxiang.png') : (message.senderAvatar || currentChat?.avatar || '/gstouxiang.png')" alt="头像">
              </div>
              <div class="message-bubble">
                <div class="message-content">{{ message.content }}</div>
                <div class="message-time">{{ formatMessageTime(message.createTime || message.timestamp) }}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="chat-modal-footer">
          <div class="chat-input-wrapper">
            <textarea
              v-model="chatInput"
              class="chat-input"
              placeholder="输入消息..."
              @keydown.enter.prevent="handleChatSend"
              rows="1"
            ></textarea>
            <button class="chat-send-btn" @click="handleChatSend" :disabled="!chatInput.trim() || chatSending">
              {{ chatSending ? '发送中...' : '发送' }}
            </button>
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

    <!-- 匹配权重配置模态框 -->
    <div v-if="showMatchWeightModal" class="modal-overlay" @click="closeMatchWeightModal">
      <div class="modal-content weight-modal-content" @click.stop>
        <div class="modal-header">
          <h3>匹配算法权重配置</h3>
          <button class="close-button" @click="closeMatchWeightModal">×</button>
        </div>
        <div class="modal-body">
          <div class="weight-form">
            <div class="weight-item">
              <label class="weight-label">技能匹配权重：</label>
              <select v-model="matchWeightForm.skillsWeight" class="weight-select">
                <option v-for="option in weightOptions" :key="option" :value="option">{{ option }}%</option>
              </select>
            </div>
            <div class="weight-item">
              <label class="weight-label">学历匹配权重：</label>
              <select v-model="matchWeightForm.educationWeight" class="weight-select">
                <option v-for="option in weightOptions" :key="option" :value="option">{{ option }}%</option>
              </select>
            </div>
            <div class="weight-item">
              <label class="weight-label">经验匹配权重：</label>
              <select v-model="matchWeightForm.experienceWeight" class="weight-select">
                <option v-for="option in weightOptions" :key="option" :value="option">{{ option }}%</option>
              </select>
            </div>
            <div class="weight-item">
              <label class="weight-label">薪资匹配权重：</label>
              <select v-model="matchWeightForm.salaryWeight" class="weight-select">
                <option v-for="option in weightOptions" :key="option" :value="option">{{ option }}%</option>
              </select>
            </div>
            <div class="weight-item">
              <label class="weight-label">显示条数：</label>
              <select v-model="displayLimit" class="weight-select">
                <option v-for="option in displayLimitOptions" :key="option.value" :value="option.value">{{ option.label }}</option>
              </select>
            </div>
            <div class="weight-summary">
              <span class="summary-label">总权重：</span>
              <span class="summary-value" :class="totalWeight === 100 ? 'valid' : 'invalid'">{{ totalWeight }}%</span>
              <span v-if="totalWeight !== 100" class="summary-error">（总权重必须为100%）</span>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="closeMatchWeightModal">取消</button>
          <button class="btn-primary" @click="confirmMatchWeight" :disabled="totalWeight !== 100">确认</button>
        </div>
      </div>
    </div>

    <!-- 编辑职位模态框 -->
    <div v-if="showEditJobModal" class="modal-overlay" @click="closeEditJobModal">
      <div class="modal-content job-modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑职位</h3>
          <button class="close-button" @click="closeEditJobModal">×</button>
        </div>
        <div class="modal-body">
          <div class="profile-form">
            <div class="form-group">
              <label for="editJobTitle" class="required">职位名称</label>
              <input type="text" id="editJobTitle" v-model="editJobForm.title" class="profile-input" placeholder="请输入职位名称">
            </div>
            <div class="form-group">
              <label for="editJobCategory" class="required">职位类别</label>
              <select id="editJobCategory" v-model="editJobForm.category" class="profile-input">
                <option value="">请选择职位类别</option>
                <option value="技术">技术</option>
                <option value="产品">产品</option>
                <option value="设计">设计</option>
                <option value="运营">运营</option>
                <option value="市场">市场</option>
                <option value="销售">销售</option>
                <option value="其他">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editWorkCity" class="required">工作城市</label>
              <select id="editWorkCity" v-model="editJobForm.workCity" class="profile-input">
                <option value="">请选择工作城市</option>
                <option value="北京">北京</option>
                <option value="上海">上海</option>
                <option value="广州">广州</option>
                <option value="深圳">深圳</option>
                <option value="杭州">杭州</option>
                <option value="其他">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editSalaryMin" class="required">最低薪资</label>
              <input type="number" id="editSalaryMin" v-model="editJobForm.salaryMin" class="profile-input" placeholder="请输入最低薪资">
            </div>
            <div class="form-group">
              <label for="editSalaryMax" class="required">最高薪资</label>
              <input type="number" id="editSalaryMax" v-model="editJobForm.salaryMax" class="profile-input" placeholder="请输入最高薪资">
            </div>
            <div class="form-group">
              <label for="editSalaryUnit">薪资单位</label>
              <select id="editSalaryUnit" v-model="editJobForm.salaryUnit" class="profile-input">
                <option value="元/月">元/月</option>
                <option value="元/年">元/年</option>
                <option value="元/小时">元/小时</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editExperienceRequired" class="required">工作经验</label>
              <select id="editExperienceRequired" v-model="editJobForm.experienceRequired" class="profile-input">
                <option value="">请选择工作经验</option>
                <option value="无经验">无经验</option>
                <option value="1年以下">1年以下</option>
                <option value="1-3年">1-3年</option>
                <option value="3-5年">3-5年</option>
                <option value="5-10年">5-10年</option>
                <option value="10年以上">10年以上</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editEducationRequired" class="required">学历要求</label>
              <select id="editEducationRequired" v-model="editJobForm.educationRequired" class="profile-input">
                <option value="">请选择学历要求</option>
                <option value="不限">不限</option>
                <option value="高中">高中</option>
                <option value="大专">大专</option>
                <option value="本科">本科</option>
                <option value="硕士">硕士</option>
                <option value="博士">博士</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editWorkType">工作性质</label>
              <select id="editWorkType" v-model="editJobForm.workType" class="profile-input">
                <option value="全职">全职</option>
                <option value="兼职">兼职</option>
                <option value="实习">实习</option>
                <option value="远程">远程</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editDescription" class="required">职位描述</label>
              <textarea id="editDescription" v-model="editJobForm.description" class="profile-input profile-textarea" placeholder="请输入职位描述"></textarea>
            </div>
            <div class="form-group">
              <label for="editRequirements" class="required">任职要求</label>
              <textarea id="editRequirements" v-model="editJobForm.requirements" class="profile-input profile-textarea" placeholder="请输入任职要求"></textarea>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="closeEditJobModal">取消</button>
          <button class="btn-primary" @click="saveEditJob">保存修改</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted, nextTick, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import WebSocketService from '../utils/websocket.js'

export default {
  name: 'CompanyDashboard',
  setup() {
    const router = useRouter()
    
    const popularityChart = ref(null)
    const trendChart = ref(null)
    const funnelChart = ref(null)
    const matchRateChart = ref(null)
    const conversionChart = ref(null)

    const companyOverview = ref({
      jobCount: 0,
      deliveryCount: 0
    })

    const interviewPassRate = ref(0)
    const avgRecruitmentCycle = ref(0)
    const recruitmentFunnelData = ref({})
    const resumeMatchRateData = ref([])
    const recruitmentConversionData = ref([])
    
    // 响应式数据
    const showDropdown = ref(false)
    const activeMenu = ref('home')
    const activeSubMenu = ref('')
    const expandedMenus = ref({
      job: false,
      resume: false,
      interview: false,
      message: false
    })
    
    // 密码修改表单数据
    const passwordForm = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    // 密码验证错误信息
    const passwordErrors = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    // 企业资料下拉列表选项
    const dropdownOptions = reactive({
      industries: [
        { value: '互联网', label: '互联网' },
        { value: '金融', label: '金融' },
        { value: '教育', label: '教育' },
        { value: '医疗', label: '医疗' },
        { value: '制造业', label: '制造业' },
        { value: '零售', label: '零售' },
        { value: '物流', label: '物流' },
        { value: '计算机软件', label: '计算机软件' },
        { value: '大数据/云计算', label: '大数据/云计算' },
        { value: '电子商务/媒体', label: '电子商务/媒体' },
        { value: '其他', label: '其他' }
      ],
      scales: [
        { value: '0-50人', label: '0-50人' },
        { value: '51-100人', label: '51-100人' },
        { value: '100-500人', label: '100-500人' },
        { value: '501-1000人', label: '501-1000人' },
        { value: '1000人以上', label: '1000人以上' }
      ],
      financingStages: [
        { value: '未融资', label: '未融资' },
        { value: '天使轮', label: '天使轮' },
        { value: 'A轮', label: 'A轮' },
        { value: 'B轮', label: 'B轮' },
        { value: 'C轮', label: 'C轮' },
        { value: 'D轮及以上', label: 'D轮及以上' },
        { value: '上市公司', label: '上市公司' }
      ],
      cities: [
        { value: '北京', label: '北京' },
        { value: '上海', label: '上海' },
        { value: '广州', label: '广州' },
        { value: '深圳', label: '深圳' },
        { value: '杭州', label: '杭州' },
        { value: '其他', label: '其他' }
      ]
    })
    
    // 企业资料表单数据
    const profileForm = ref({
      companyName: '',
      username: '',
      industry: '',
      scale: '',
      financingStage: '',
      city: '',
      address: '',
      phone: '',
      email: '',
      description: '',
      logo: localStorage.getItem('company_logo') || null
    })

    // Logo文件和预览
    const logoFile = ref(null)

    const chatList = ref([])
    const chatListLoading = ref(false)
    const chatListError = ref('')
    const chatModalVisible = ref(false)
    const currentChat = ref(null)
    const chatMessages = ref([])
    const chatInput = ref('')
    const chatSending = ref(false)
    const chatMessagesRef = ref(null)
    const logoPreview = ref(null)
    
    // 职位列表数据
    const jobList = ref([])
    const jobLoading = ref(false)
    const jobErrorMessage = ref('')
    const jobSearchType = ref('title')
    const jobSearchKeyword = ref('')
    const jobCurrentPage = ref(1)
    const jobPageSize = ref(5)
    const totalJobs = ref(0)
    
    // 岗位简历数据
    const jobResumeList = ref([])
    const jobResumeLoading = ref(false)
    const jobResumeErrorMessage = ref('')
    const expandedJobs = ref({})
    const showResumeModal = ref(false)
    const currentResume = ref(null)
    
    // 简历统计数据
    const resumeAnalyticsData = ref({
      totalJobs: 0,
      totalDeliveries: 0
    })
    const allDeliveries = ref([])
    const resumeAnalyticsLoading = ref(false)
    const resumeAnalyticsErrorMessage = ref('')
    const resumeAnalyticsCurrentPage = ref(1)
    const resumeAnalyticsPageSize = ref(10)
    const totalResumeAnalytics = ref(0)
    
    // 面试安排数据
    const interviewingRecords = ref([])
    const interviewingLoading = ref(false)
    const interviewingErrorMessage = ref('')
    
    // 面试记录数据
    const hiredRecords = ref([])
    const hiredLoading = ref(false)
    const hiredErrorMessage = ref('')
    
    // 通过初筛的简历数据
    const passedInitialScreening = ref([])
    const passedScreeningLoading = ref(false)
    const passedScreeningErrorMessage = ref('')
    
    // 英才智库的简历数据（被标记为感兴趣的简历）
    const interestedResumes = ref([])
    
    // 按岗位分组的通过初筛简历
    const groupedPassedScreening = computed(() => {
      const groups = {}
      passedInitialScreening.value.forEach(item => {
        if (!groups[item.positionId]) {
          groups[item.positionId] = {
            positionId: item.positionId,
            jobTitle: item.jobTitle,
            deliveryRecords: []
          }
        }
        groups[item.positionId].deliveryRecords.push(item)
      })
      return Object.values(groups)
    })
    
    // 按岗位分组的感兴趣简历（英才智库）
    const groupedInterestedResumes = computed(() => {
      const groups = {}
      interestedResumes.value.forEach(item => {
        if (!groups[item.positionId]) {
          groups[item.positionId] = {
            positionId: item.positionId,
            jobTitle: item.jobTitle,
            deliveryRecords: []
          }
        }
        groups[item.positionId].deliveryRecords.push(item)
      })
      return Object.values(groups)
    })
    
    // 从 localStorage 加载通过初筛的简历数据
    const loadPassedScreeningFromStorage = () => {
      try {
        const companyId = localStorage.getItem('company_id')
        const stored = localStorage.getItem(`passedInitialScreening_${companyId}`)
        if (stored) {
          passedInitialScreening.value = JSON.parse(stored)
        }
      } catch (error) {
        passedInitialScreening.value = []
      }
    }
    
    // 保存通过初筛的简历数据到 localStorage
    const savePassedScreeningToStorage = () => {
      try {
        const companyId = localStorage.getItem('company_id')
        localStorage.setItem(`passedInitialScreening_${companyId}`, JSON.stringify(passedInitialScreening.value))
      } catch (error) {
      }
    }
    
    // 从 localStorage 加载英才智库的简历数据
    const loadInterestedResumesFromStorage = () => {
      try {
        const companyId = localStorage.getItem('company_id')
        const stored = localStorage.getItem(`interestedResumes_${companyId}`)
        if (stored) {
          interestedResumes.value = JSON.parse(stored)
        }
      } catch (error) {
        interestedResumes.value = []
      }
    }
    
    // 保存英才智库的简历数据到 localStorage
    const saveInterestedResumesToStorage = () => {
      try {
        const companyId = localStorage.getItem('company_id')
        localStorage.setItem(`interestedResumes_${companyId}`, JSON.stringify(interestedResumes.value))
      } catch (error) {
      }
    }
    
    // 匹配权重配置弹窗
    const showMatchWeightModal = ref(false)
    const currentMatchPositionId = ref(null)
    const matchWeightForm = ref({
      skillsWeight: 40,
      educationWeight: 20,
      experienceWeight: 20,
      salaryWeight: 20
    })
    const weightOptions = [0, 5, 10, 15, 20, 25, 30, 35, 40, 45, 50]
    const displayLimitOptions = [
      { value: 0, label: '全部显示' },
      { value: 5, label: '前5条' },
      { value: 10, label: '前10条' },
      { value: 15, label: '前15条' },
      { value: 20, label: '前20条' }
    ]
    const displayLimit = ref(0)
    
    // 发布职位表单数据
    const jobForm = ref({
      title: '',
      category: '',
      workCity: '',
      salaryMin: '',
      salaryMax: '',
      salaryUnit: '元/月',
      experienceRequired: '',
      educationRequired: '',
      workType: '全职',
      description: '',
      requirements: ''
    })

    // 编辑职位相关数据
    const showEditJobModal = ref(false)
    const currentEditingJobId = ref(null)
    const editJobForm = ref({
      title: '',
      category: '',
      workCity: '',
      salaryMin: '',
      salaryMax: '',
      salaryUnit: '元/月',
      experienceRequired: '',
      educationRequired: '',
      workType: '全职',
      description: '',
      requirements: ''
    })
    
    // 计算属性：页面标题
    const pageTitle = computed(() => {
      if (activeMenu.value === 'home') return '系统首页'
      if (activeMenu.value === 'profile') return '企业资料'
      if (activeMenu.value === 'change-password') return '修改密码'
      if (activeSubMenu.value === 'job-list') return '职位列表'
      if (activeSubMenu.value === 'job-publish') return '发布职位'
      if (activeSubMenu.value === 'resume-list') return '智能筛选'
      if (activeSubMenu.value === 'resume-filter') return '简历复筛'
      if (activeSubMenu.value === 'talent-pool') return '英才智库'
      if (activeSubMenu.value === 'resume-analytics') return '简历统计'
      if (activeSubMenu.value === 'interview-schedule') return '面试安排'
      if (activeSubMenu.value === 'interview-records') return '面试记录'
      if (activeSubMenu.value === 'message-list') return '消息列表'
      return '系统首页'
    })
    
    // 计算属性：总权重
    const totalWeight = computed(() => {
      return matchWeightForm.value.skillsWeight + 
             matchWeightForm.value.educationWeight + 
             matchWeightForm.value.experienceWeight + 
             matchWeightForm.value.salaryWeight
    })
    
    // 切换主菜单
    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      activeSubMenu.value = ''
      // 关闭所有子菜单
      Object.keys(expandedMenus.value).forEach(key => {
        expandedMenus.value[key] = false
      })

      // 如果切换到系统首页，重新获取数据和初始化图表
      if (menuKey === 'home') {
        fetchCompanyOverview()
        fetchJobPopularity()
        fetchDeliveryTrend()
        fetchInterviewPassRate()
        fetchRecruitmentCycle()
        fetchRecruitmentFunnel()
        fetchResumeMatchRate()
        fetchRecruitmentConversion()
      }
    }
    
    // 切换子菜单
    const switchSubMenu = (subMenuKey) => {
      activeSubMenu.value = subMenuKey
      activeMenu.value = ''
      
      // 如果切换到职位列表菜单，获取职位列表数据
      if (subMenuKey === 'job-list') {
        fetchJobList()
      }
      
      // 如果切换到智能筛选菜单，获取岗位简历数据
      if (subMenuKey === 'resume-list') {
        fetchJobResumeList()
      }
      
      // 如果切换到简历复筛菜单
      if (subMenuKey === 'resume-filter') {
        // 重新加载通过初筛的简历数据，确保页面及时更新
        loadPassedScreeningFromStorage()
      }
      
      // 如果切换到英才智库菜单
      if (subMenuKey === 'talent-pool') {
        // 重新加载英才智库的简历数据，确保页面及时更新
        loadInterestedResumesFromStorage()
      }
      
      // 如果切换到简历统计菜单，获取简历统计数据
      if (subMenuKey === 'resume-analytics') {
        fetchResumeAnalytics()
      }
      
      // 如果切换到面试安排菜单，获取面试中的简历数据
      if (subMenuKey === 'interview-schedule') {
        fetchInterviewingRecords()
      }
      
      // 如果切换到面试记录菜单，获取已录用的简历数据
      if (subMenuKey === 'interview-records') {
        fetchHiredRecords()
      }
      
      // 如果切换到消息列表菜单，获取消息列表数据
      if (subMenuKey === 'message-list') {
        fetchChatList()
      }
    }
    
    // 切换子菜单展开状态
    const toggleSubMenu = (menuKey) => {
      expandedMenus.value[menuKey] = !expandedMenus.value[menuKey]
    }
    
    // 退出登录
    const logout = () => {
      if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('company_token')
        router.push('/login')
      }
    }

    const fetchChatList = async () => {
      chatListLoading.value = true
      chatListError.value = ''
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const response = await fetch('/api/chat/conversations', {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200 && data.data) {
          chatList.value = data.data
        } else {
          chatList.value = []
        }
      } catch (error) {
        chatListError.value = '加载消息列表失败'
        chatList.value = []
      } finally {
        chatListLoading.value = false
      }
    }

    const formatChatTime = (timestamp) => {
      if (!timestamp) return ''
      const date = new Date(timestamp)
      const now = new Date()
      const diff = now - date

      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${month}-${day}`
    }

    const openChat = async (chat) => {
      currentChat.value = chat
      chatMessages.value = []
      chatModalVisible.value = true

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const response = await fetch(`/api/chat/conversation?otherUserId=${chat.userId}&otherUserType=jobseeker&jobId=${chat.jobId || 0}`, {
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (data.code === 200 && data.data) {
          chatMessages.value = data.data.map(msg => ({
            role: msg.senderType === 'company' ? 'assistant' : 'user',
            content: msg.content,
            timestamp: msg.createTime,
            senderAvatar: msg.senderAvatar,
            senderId: msg.senderId,
            senderType: msg.senderType,
            createTime: msg.createTime
          }))
          scrollToBottom()
        }
      } catch (error) {
      }
    }

    const closeChatModal = () => {
      chatModalVisible.value = false
      currentChat.value = null
      chatMessages.value = []
    }

    const formatMessageTime = (timeStr) => {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
      
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    }

    const isSentByMe = (message) => {
      // 简化判断逻辑，直接使用 role 字段
      return message.role === 'assistant'
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (chatMessagesRef.value) {
          chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
        }
      })
    }

    const handleChatSend = async () => {
      if (!chatInput.value.trim() || chatSending.value || !currentChat.value) return

      const userMessage = chatInput.value.trim()
      const companyId = localStorage.getItem('company_id')
      chatMessages.value.push({
        role: 'assistant',
        content: userMessage,
        timestamp: new Date().toISOString(),
        senderId: companyId,
        senderType: 'company',
        createTime: new Date().toISOString()
      })

      chatInput.value = ''
      chatSending.value = true
      scrollToBottom()

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const response = await fetch('/api/chat/send', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            receiverId: currentChat.value.userId,
            receiverType: 'jobseeker',
            content: userMessage,
            jobId: currentChat.value.jobId || null
          })
        })

        const data = await response.json()
        if (data.code !== 200) {
          alert('发送失败，请重试')
        }
      } catch (error) {
        alert('发送失败，请重试')
      } finally {
        chatSending.value = false
      }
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
    
    // 提交密码修改
    const submitChangePassword = async () => {
      // 先验证所有字段
      validatePasswordField('oldPassword', passwordForm.value.oldPassword)
      validatePasswordField('newPassword', passwordForm.value.newPassword)
      validatePasswordField('confirmPassword', passwordForm.value.confirmPassword)
      
      // 检查新密码和确认密码是否一致
      if (passwordForm.value.newPassword && passwordForm.value.confirmPassword) {
        if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
          passwordErrors.value.confirmPassword = '新密码和确认密码不一致'
        }
      }
      
      // 检查是否有错误
      if (Object.values(passwordErrors.value).some(error => error)) {
        return
      }
      
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        const response = await fetch('/api/company/change-password', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            oldPassword: passwordForm.value.oldPassword,
            newPassword: passwordForm.value.newPassword,
            confirmPassword: passwordForm.value.confirmPassword
          })
        })
        
        if (response.ok) {
          alert('密码修改成功，请重新登录')
          // 延迟1秒后清除本地存储并跳转到登录页面，确保用户看到成功提示
          setTimeout(() => {
            localStorage.removeItem('company_token')
            router.push('/login')
          }, 1000)
        } else {
          const data = await response.json()
          alert(`密码修改失败：${data.message || '请检查当前密码是否正确'}`)
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 获取当前企业信息
    const fetchCompanyInfo = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        const response = await fetch('/api/company/current', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        if (response.ok) {
          const data = await response.json()
          if (data.code === 200 && data.data) {
            const company = data.data
            profileForm.value = {
              companyName: company.companyName || '',
              username: company.username || '',
              industry: company.industry || '',
              scale: company.scale || '',
              financingStage: company.financingStage || '',
              city: company.city || '',
              address: company.address || '',
              phone: company.contactPhone || '',
              email: company.contactEmail || '',
              description: company.description || '',
              logo: company.logo
            }
          }
        } else {
          const errorData = await response.json()
          alert(`获取企业信息失败：${errorData.message || '未知错误'}`)
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    // 处理logo上传
    const handleLogoUpload = (event) => {
      const file = event.target.files[0]
      if (!file) return

      // 验证文件类型
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
      if (!allowedTypes.includes(file.type)) {
        alert('请上传jpg、jpeg、png、gif或webp格式的图片')
        return
      }

      // 验证文件大小（5MB）
      const maxSize = 5 * 1024 * 1024
      if (file.size > maxSize) {
        alert('图片大小不能超过5MB')
        return
      }

      logoFile.value = file
      logoPreview.value = URL.createObjectURL(file)
      profileForm.value.logo = logoPreview.value

      // 清空文件输入，允许重复上传同一文件
      event.target.value = ''
    }

    // 保存企业资料
    const saveProfile = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        // 如果有新的logo文件，先上传logo
        if (logoFile.value) {
          const formData = new FormData()
          formData.append('file', logoFile.value)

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
            profileForm.value.logo = imageUrl
          } else {
            alert(`图片上传失败：${uploadData.message || '未知错误'}`)
            return
          }
        }

        // 更新企业资料
        const response = await fetch('/api/company/update', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            industry: profileForm.value.industry,
            scale: profileForm.value.scale,
            financingStage: profileForm.value.financingStage,
            city: profileForm.value.city,
            address: profileForm.value.address,
            phone: profileForm.value.phone,
            email: profileForm.value.email,
            description: profileForm.value.description,
            logo: profileForm.value.logo
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('提交修改申请成功，请等待管理员审核')
          logoFile.value = null
          logoPreview.value = null
          fetchCompanyInfo()
        } else {
          alert(`提交修改申请失败：${data.message || '未知错误'}`)
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 获取职位列表数据
    const fetchJobList = async () => {
      jobLoading.value = true
      jobErrorMessage.value = ''
      
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        // 构建查询参数
        const params = new URLSearchParams()
        params.append('page', jobCurrentPage.value)
        params.append('pageSize', jobPageSize.value)
        params.append('searchType', jobSearchType.value)
        if (jobSearchKeyword.value) {
          params.append('keyword', jobSearchKeyword.value)
        }
        
        const response = await fetch(`/api/job/list?${params.toString()}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const data = await response.json()
        
        if (response.ok && data.code === 200) {
          jobList.value = data.data.list || []
          totalJobs.value = data.data.total || 0
        } else {
          jobErrorMessage.value = data.message || '获取职位列表失败'
          jobList.value = []
          totalJobs.value = 0
        }
      } catch (error) {
        jobErrorMessage.value = '网络错误，请稍后重试'
        jobList.value = []
        totalJobs.value = 0
      } finally {
        jobLoading.value = false
      }
    }
    
    // 获取岗位简历数据
    const fetchJobResumeList = async () => {
      jobResumeLoading.value = true
      jobResumeErrorMessage.value = ''
      
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        const response = await fetch('/api/delivery/company-deliveries', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const data = await response.json()
        
        if (response.ok && data.code === 200) {
          jobResumeList.value = data.data || []
        } else {
          jobResumeErrorMessage.value = data.message || '获取岗位简历失败'
          jobResumeList.value = []
        }
      } catch (error) {
        jobResumeErrorMessage.value = '网络错误，请稍后重试'
        jobResumeList.value = []
      } finally {
        jobResumeLoading.value = false
      }
    }
    
    // 获取简历统计数据
    const fetchResumeAnalytics = async () => {
      resumeAnalyticsLoading.value = true
      resumeAnalyticsErrorMessage.value = ''
      
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        // 获取统计数据
        const statsResponse = await fetch('/api/statistics/company-overview', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const statsData = await statsResponse.json()
        
        if (statsResponse.ok && statsData.code === 200) {
          resumeAnalyticsData.value.totalJobs = statsData.data.jobCount || 0
          resumeAnalyticsData.value.totalDeliveries = statsData.data.deliveryCount || 0
        } else {
          resumeAnalyticsErrorMessage.value = statsData.message || '获取统计数据失败'
        }
        
        // 获取所有投递记录
        const deliveriesResponse = await fetch('/api/delivery/company-deliveries', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const deliveriesData = await deliveriesResponse.json()
        
        if (deliveriesResponse.ok && deliveriesData.code === 200) {
          // 展开所有岗位的投递记录
          const allDeliveriesList = []
          deliveriesData.data.forEach(jobGroup => {
            if (jobGroup.deliveryRecords && jobGroup.deliveryRecords.length > 0) {
              jobGroup.deliveryRecords.forEach(record => {
                allDeliveriesList.push({
                  id: record.id,
                  jobTitle: jobGroup.title,
                  jobSeekerName: record.jobSeeker ? record.jobSeeker.realName : '-',
                  deliveryTime: record.deliveryTime,
                  status: record.status
                })
              })
            }
          })
          
          // 分页处理
          totalResumeAnalytics.value = allDeliveriesList.length
          const startIndex = (resumeAnalyticsCurrentPage.value - 1) * resumeAnalyticsPageSize.value
          const endIndex = startIndex + resumeAnalyticsPageSize.value
          allDeliveries.value = allDeliveriesList.slice(startIndex, endIndex)
        } else {
          allDeliveries.value = []
          totalResumeAnalytics.value = 0
        }
      } catch (error) {
        resumeAnalyticsErrorMessage.value = '网络错误，请稍后重试'
        allDeliveries.value = []
        totalResumeAnalytics.value = 0
      } finally {
        resumeAnalyticsLoading.value = false
      }
    }
    
    // 简历统计分页处理
    const handleResumeAnalyticsPageChange = (page) => {
      if (page < 1 || page > Math.ceil(totalResumeAnalytics.value / resumeAnalyticsPageSize.value)) {
        return
      }
      resumeAnalyticsCurrentPage.value = page
      fetchResumeAnalytics()
    }
    
    // 展开/收起岗位投递记录
    const toggleJobExpansion = (positionId) => {
      expandedJobs.value[positionId] = !expandedJobs.value[positionId]
    }

    // 打开权重配置弹窗
    const openMatchWeightModal = (positionId) => {
      currentMatchPositionId.value = positionId
      showMatchWeightModal.value = true
    }

    // 关闭权重配置弹窗
    const closeMatchWeightModal = () => {
      showMatchWeightModal.value = false
      currentMatchPositionId.value = null
    }

    // 关闭编辑职位模态框
    const closeEditJobModal = () => {
      showEditJobModal.value = false
      currentEditingJobId.value = null
      // 重置表单
      editJobForm.value = {
        title: '',
        category: '',
        workCity: '',
        salaryMin: '',
        salaryMax: '',
        salaryUnit: '元/月',
        experienceRequired: '',
        educationRequired: '',
        workType: '全职',
        description: '',
        requirements: ''
      }
    }

    // 保存编辑职位
    const saveEditJob = async () => {
      // 表单验证
      if (!editJobForm.value.title || !editJobForm.value.title.trim()) {
        alert('请输入职位名称')
        return
      }
      if (!editJobForm.value.category || !editJobForm.value.category.trim()) {
        alert('请选择职位类别')
        return
      }
      if (!editJobForm.value.workCity || !editJobForm.value.workCity.trim()) {
        alert('请选择工作城市')
        return
      }
      if (!editJobForm.value.salaryMin || editJobForm.value.salaryMin <= 0) {
        alert('请输入有效的最低薪资')
        return
      }
      if (!editJobForm.value.salaryMax || editJobForm.value.salaryMax <= 0) {
        alert('请输入有效的最高薪资')
        return
      }
      if (parseFloat(editJobForm.value.salaryMin) > parseFloat(editJobForm.value.salaryMax)) {
        alert('最低薪资不能大于最高薪资')
        return
      }
      if (!editJobForm.value.experienceRequired) {
        alert('请选择工作经验')
        return
      }
      if (!editJobForm.value.educationRequired || !editJobForm.value.educationRequired.trim()) {
        alert('请选择学历要求')
        return
      }
      if (!editJobForm.value.description || !editJobForm.value.description.trim()) {
        alert('请输入职位描述')
        return
      }
      if (!editJobForm.value.requirements || !editJobForm.value.requirements.trim()) {
        alert('请输入任职要求')
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const jobId = currentEditingJobId.value
        if (!jobId) return

        const jobData = {
          title: editJobForm.value.title.trim(),
          category: editJobForm.value.category.trim(),
          workCity: editJobForm.value.workCity.trim(),
          salaryMin: parseFloat(editJobForm.value.salaryMin),
          salaryMax: parseFloat(editJobForm.value.salaryMax),
          salaryUnit: editJobForm.value.salaryUnit,
          experienceRequired: editJobForm.value.experienceRequired,
          educationRequired: editJobForm.value.educationRequired.trim(),
          workType: editJobForm.value.workType,
          description: editJobForm.value.description.trim(),
          requirements: editJobForm.value.requirements.trim()
        }

        const response = await fetch(`/api/job/update/${jobId}`, {
          method: 'PUT',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify(jobData)
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('编辑职位成功')
          closeEditJobModal()
          fetchJobList() // 刷新职位列表
        } else {
          alert(data.message || '编辑职位失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }

    // 确认权重配置并排序
    const confirmMatchWeight = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const positionId = currentMatchPositionId.value
        if (!positionId) return

        const job = jobResumeList.value.find(j => j.positionId === positionId)
        if (!job) return

        const weightConfig = {
              positionId: positionId,
              skillsWeight: matchWeightForm.value.skillsWeight,
              educationWeight: matchWeightForm.value.educationWeight,
              experienceWeight: matchWeightForm.value.experienceWeight,
              salaryWeight: matchWeightForm.value.salaryWeight,
              displayLimit: displayLimit.value
            }

        const response = await fetch('/api/match/weight/config', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify(weightConfig)
        })

        if (!response.ok) {
          throw new Error('权重配置保存失败')
        }

        job.matchSorted = true
        await loadJobDeliveriesWithMatch(positionId)
        




        
        // 自动标记为合适并添加到通过初筛列表
        if (job.deliveryRecords && job.deliveryRecords.length > 0) {
          const limit = displayLimit.value
          const records = job.deliveryRecords
          
          // 标记为合适，并添加到通过初筛列表
          for (let i = 0; i < records.length; i++) {
            const record = records[i]
            
            // 如果状态是不合适（5）或已录用（4），跳过，不能修改状态
            if (record.status === 5 || record.status === 4) {
              continue
            }
            
            // 标记为合适
            if (record.status !== 2) {
              const success = await markDeliveryStatus(record.id, 2)
              if (success) {
                record.status = 2
              }
            }
            
            // 添加到通过初筛列表
            addToPassedScreening(record, job)
          }
        }
        
        closeMatchWeightModal()
      } catch (error) {
        alert('排序失败，请稍后重试')
      }
    }
    
    // 标记投递状态
    const markDeliveryStatus = async (deliveryId, status) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return false
        
        const endpointMap = {
          2: 'suitable',
          5: 'unsuitable',
          1: 'interested'
        }
        
        const endpoint = endpointMap[status]
        if (!endpoint) return false
        
        const response = await fetch(`/api/delivery/${endpoint}`, {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({ deliveryId })
        })
        
        const data = await response.json()
        return response.ok && data.code === 200
      } catch (error) {
        return false
      }
    }
    
    // 添加到通过初筛的简历列表
    const addToPassedScreening = (record, job) => {
      // 如果状态是不合适（5）或已录用（4）或面试中（3），不能添加到通过初筛列表
      if (record.status === 5 || record.status === 4 || record.status === 3) {
        return
      }
      
      const existingIndex = passedInitialScreening.value.findIndex(
        item => item.id === record.id
      )
      
      if (existingIndex === -1) {
        // 如果记录不存在，添加新记录
        passedInitialScreening.value.push({
          id: record.id,
          positionId: job.positionId,
          jobTitle: job.title,
          jobSeekerName: record.jobSeeker?.realName || '-',
          education: record.resume?.education || '-',
          major: record.resume?.major || '-',
          matchScore: record.matchScore || 0,
          deliveryTime: record.deliveryTime,
          status: 2,
          resume: record.resume,
          jobSeeker: record.jobSeeker
        })
      } else {
        // 如果记录已存在，更新状态为合适
        passedInitialScreening.value[existingIndex].status = 2
      }
      
      // 保存到 localStorage
      savePassedScreeningToStorage()
    }
    
    // 添加到英才智库的简历列表
    const addToInterestedResumes = (record, job) => {
      // 如果状态是不合适（5）或已录用（4），不能添加到英才智库
      if (record.status === 5 || record.status === 4) {
        return
      }
      
      const existingIndex = interestedResumes.value.findIndex(
        item => item.id === record.id
      )
      
      if (existingIndex === -1) {
        // 如果记录不存在，添加新记录
        interestedResumes.value.push({
          id: record.id,
          positionId: job.positionId,
          jobTitle: job.title,
          jobSeekerName: record.jobSeeker?.realName || '-',
          education: record.resume?.education || '-',
          major: record.resume?.major || '-',
          matchScore: record.matchScore || 0,
          deliveryTime: record.deliveryTime,
          status: 1,
          resume: record.resume,
          jobSeeker: record.jobSeeker
        })
      } else {
        // 如果记录已存在，更新状态为感兴趣
        interestedResumes.value[existingIndex].status = 1
      }
      
      // 保存到 localStorage
      saveInterestedResumesToStorage()
    }

    // 按匹配度排序
    const sortByMatchScore = async (positionId) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const job = jobResumeList.value.find(j => j.positionId === positionId)
        if (!job) return

        if (job.matchSorted) {
          job.matchSorted = false
          await loadJobDeliveries(positionId)
        } else {
          job.matchSorted = true
          await loadJobDeliveriesWithMatch(positionId)
        }
      } catch (error) {
        alert('排序失败，请稍后重试')
      }
    }

    // 加载带匹配分数的投递记录
    const loadJobDeliveriesWithMatch = async (positionId) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch(`/api/delivery/company-deliveries-with-match?positionId=${positionId}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          const job = jobResumeList.value.find(j => j.positionId === positionId)
          if (job && data.data && data.data.length > 0) {
            job.deliveryRecords = data.data[0].deliveryRecords || []
          }
        } else {
          alert(data.message || '获取匹配度数据失败')
        }
      } catch (error) {
        alert('获取匹配度数据失败，请稍后重试')
      }
    }

    // 加载投递记录
    const loadJobDeliveries = async (positionId) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/company-deliveries', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          const job = jobResumeList.value.find(j => j.positionId === positionId)
          if (job) {
            const jobData = data.data.find(j => j.positionId === positionId)
            if (jobData) {
              job.deliveryRecords = jobData.deliveryRecords || []
            }
          }
        }
      } catch (error) {
      }
    }

    // 获取面试中的简历记录
    const fetchInterviewingRecords = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        interviewingLoading.value = true
        interviewingErrorMessage.value = ''

        const response = await fetch('/api/delivery/interviewing-records', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          const rawData = data.data || []
          
          const formattedData = rawData.map(job => {
            const formattedRecords = job.deliveryRecords.map(record => ({
              id: record.id,
              positionId: job.positionId,
              jobTitle: job.title,
              jobSeekerName: record.jobSeeker?.realName || '-',
              education: record.resume?.education || '-',
              major: record.resume?.major || '-',
              deliveryTime: record.deliveryTime,
              status: record.status,
              resume: record.resume,
              jobSeeker: record.jobSeeker,
              resumeId: record.resumeId,
              seekerId: record.seekerId
            }))
            
            return {
              positionId: job.positionId,
              jobTitle: job.title,
              deliveryRecords: formattedRecords
            }
          })
          
          interviewingRecords.value = formattedData
        } else {
          interviewingErrorMessage.value = data.message || '获取面试中记录失败'
        }
      } catch (error) {
        interviewingErrorMessage.value = '网络错误，请稍后重试'
      } finally {
        interviewingLoading.value = false
      }
    }

    // 获取已录用的简历记录
    const fetchHiredRecords = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        hiredLoading.value = true
        hiredErrorMessage.value = ''

        const response = await fetch('/api/delivery/hired-records', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          const rawData = data.data || []
          
          const formattedData = rawData.map(job => {
            const formattedRecords = job.deliveryRecords.map(record => ({
              id: record.id,
              positionId: job.positionId,
              jobTitle: job.title,
              jobSeekerName: record.jobSeeker?.realName || '-',
              education: record.resume?.education || '-',
              major: record.resume?.major || '-',
              deliveryTime: record.deliveryTime,
              status: record.status,
              resume: record.resume,
              jobSeeker: record.jobSeeker,
              resumeId: record.resumeId
            }))
            
            return {
              positionId: job.positionId,
              jobTitle: job.title,
              deliveryRecords: formattedRecords
            }
          })
          
          hiredRecords.value = formattedData
        } else {
          hiredErrorMessage.value = data.message || '获取已录用记录失败'
        }
      } catch (error) {
        hiredErrorMessage.value = '网络错误，请稍后重试'
      } finally {
        hiredLoading.value = false
      }
    }

    // 获取匹配度分数的样式类
    const getMatchScoreClass = (score) => {
      if (score === null || score === undefined) return ''
      if (score >= 80) return 'match-high'
      if (score >= 60) return 'match-medium'
      return 'match-low'
    }
    
    // 格式化投递状态
    const formatDeliveryStatus = (status) => {
      const statusMap = {
        0: '待查看',
        1: '感兴趣',
        2: '合适',
        3: '面试中',
        4: '已录用',
        5: '不合适'
      }
      return statusMap[status] || '未知'
    }
    
    // 获取投递状态样式类
    const getStatusClass = (status) => {
      const classMap = {
        0: 'status-pending',
        1: 'status-interested',
        2: 'status-suitable',
        3: 'status-interviewing',
        4: 'status-hired',
        5: 'status-unsuitable'
      }
      return classMap[status] || ''
    }
    
    // 查看简历
    const viewResume = async (record) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const resumeId = record.resumeId || record.resume?.id
        if (!resumeId) {
          alert('简历信息不完整')
          return
        }

        const response = await fetch(`/api/resume/company-view/${resumeId}`, {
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
    
    // 从英才智库标记为合适
    const handleSuitableFromTalentPool = async (record) => {
      if (!confirm(`确定要标记 ${record.jobSeekerName || '该求职者'} 为合适吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/suitable', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          
          // 从英才智库移除
          const index = interestedResumes.value.findIndex(item => item.id === record.id)
          if (index !== -1) {
            interestedResumes.value.splice(index, 1)
            saveInterestedResumesToStorage()
          }
          
          // 添加到通过初筛列表
          const job = jobResumeList.value.find(j => j.positionId === record.positionId)
          if (job) {
            addToPassedScreening(record, job)
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 从英才智库标记为不合适
    const handleUnsuitableFromTalentPool = async (record) => {
      if (!confirm(`确定要标记 ${record.jobSeekerName || '该求职者'} 为不合适吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/unsuitable', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          
          // 从英才智库移除
          const index = interestedResumes.value.findIndex(item => item.id === record.id)
          if (index !== -1) {
            interestedResumes.value.splice(index, 1)
            saveInterestedResumesToStorage()
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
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
    
    // 感兴趣
    const handleInterested = async (record) => {
      // 如果状态是不合适（5）或已录用（4），不能修改状态
      if (record.status === 5 || record.status === 4) {
        alert('该记录状态已确定，不能修改')
        return
      }
      
      if (!confirm(`确定要标记 ${record.jobSeeker?.realName || '该求职者'} 为感兴趣吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/interested', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          fetchJobResumeList()
          
          // 从通过初筛列表中移除标记为感兴趣的简历
          const index = passedInitialScreening.value.findIndex(item => item.id === record.id)
          if (index !== -1) {
            passedInitialScreening.value.splice(index, 1)
            savePassedScreeningToStorage()
          }
          
          // 添加到英才智库
          const job = jobResumeList.value.find(j => j.positionId === record.positionId)
          if (job) {
            addToInterestedResumes(record, job)
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 合适
    const handleSuitable = async (record) => {
      // 如果状态是不合适（5）或已录用（4），不能修改状态
      if (record.status === 5 || record.status === 4) {
        alert('该记录状态已确定，不能修改')
        return
      }
      
      if (!confirm(`确定要标记 ${record.jobSeeker?.realName || '该求职者'} 为合适吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/suitable', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          fetchJobResumeList()
          
          // 查找对应的岗位信息
          const job = jobResumeList.value.find(j => j.positionId === record.positionId)
          if (job) {
            // 添加到通过初筛列表
            addToPassedScreening(record, job)
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 不合适
    const handleUnsuitable = async (record) => {
      // 如果状态是已录用（4），不能修改状态
      if (record.status === 4) {
        alert('该记录状态已确定，不能修改')
        return
      }
      
      if (!confirm(`确定要标记 ${record.jobSeekerName || '该求职者'} 为不合适吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/unsuitable', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          fetchJobResumeList()
          fetchInterviewingRecords()
          
          // 从通过初筛列表中移除
          const index = passedInitialScreening.value.findIndex(item => item.id === record.id)
          if (index !== -1) {
            const positionId = record.positionId
            passedInitialScreening.value.splice(index, 1)
            savePassedScreeningToStorage()
            
            // 检查该岗位是否还有记录，如果没有则收起
            const remainingRecords = passedInitialScreening.value.filter(item => item.positionId === positionId)
            if (remainingRecords.length === 0) {
              expandedJobs.value[positionId] = false
            }
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 面试中
    const handleInterviewing = async (record) => {
      // 如果状态是不合适（5）或已录用（4），不能修改状态
      if (record.status === 5 || record.status === 4) {
        alert('该记录状态已确定，不能修改')
        return
      }
      
      if (!confirm(`确定要标记 ${record.jobSeekerName || '该求职者'} 为面试中吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/interviewing', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('标记成功')
          fetchJobResumeList()
          
          // 从通过初筛列表中移除
          const index = passedInitialScreening.value.findIndex(item => item.id === record.id)
          if (index !== -1) {
            const positionId = record.positionId
            passedInitialScreening.value.splice(index, 1)
            savePassedScreeningToStorage()
            
            // 检查该岗位是否还有记录，如果没有则收起
            const remainingRecords = passedInitialScreening.value.filter(item => item.positionId === positionId)
            if (remainingRecords.length === 0) {
              expandedJobs.value[positionId] = false
            }
          }
        } else {
          alert(data.message || '标记失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 已录用
    const handleHired = async (record) => {
      // 如果状态是不合适（5）或已录用（4），不能修改状态
      if (record.status === 5 || record.status === 4) {
        alert('该记录状态已确定，不能修改')
        return
      }
      
      if (!confirm(`确定要录用 ${record.jobSeekerName || '该求职者'} 吗？`)) {
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          alert('请先登录')
          return
        }

        const response = await fetch('/api/delivery/hired', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            deliveryId: record.id
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('已录用')
          
          // 如果在面试安排菜单，从面试安排列表中移除
          if (activeSubMenu.value === 'interview-schedule') {
            const index = interviewingRecords.value.findIndex(job => 
              job.deliveryRecords.some(r => r.id === record.id)
            )
            if (index !== -1) {
              const job = interviewingRecords.value[index]
              const recordIndex = job.deliveryRecords.findIndex(r => r.id === record.id)
              if (recordIndex !== -1) {
                const positionId = record.positionId
                job.deliveryRecords.splice(recordIndex, 1)
                
                // 检查该岗位是否还有记录，如果没有则收起
                if (job.deliveryRecords.length === 0) {
                  expandedJobs.value[positionId] = false
                  interviewingRecords.value.splice(index, 1)
                }
              }
            }
          }
          
          // 刷新面试记录列表
          fetchHiredRecords()
        } else {
          alert(data.message || '操作失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 搜索职位
    const handleJobSearch = () => {
      jobCurrentPage.value = 1
      fetchJobList()
    }
    
    // 重置搜索
    const handleJobReset = () => {
      jobSearchType.value = 'title'
      jobSearchKeyword.value = ''
      jobCurrentPage.value = 1
      fetchJobList()
    }
    
    // 分页切换
    const handleJobPageChange = (page) => {
      jobCurrentPage.value = page
      fetchJobList()
    }
    
    // 编辑职位
    const handleJobEdit = async (jobId) => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        // 调用后端接口获取职位详情
        const response = await fetch(`/api/job/${jobId}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          const job = data.data
          // 填充编辑表单
          editJobForm.value = {
            title: job.title || '',
            category: job.category || '',
            workCity: job.workCity || '',
            salaryMin: job.salaryMin || '',
            salaryMax: job.salaryMax || '',
            salaryUnit: job.salaryUnit || '元/月',
            experienceRequired: job.experienceRequired || '',
            educationRequired: job.educationRequired || '',
            workType: job.workType || '全职',
            description: job.description || '',
            requirements: job.requirements || ''
          }
          currentEditingJobId.value = jobId
          showEditJobModal.value = true
        } else {
          alert(data.message || '获取职位详情失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 删除职位
    const handleJobDelete = async (jobId) => {
      if (confirm('确定要删除该职位吗？')) {
        try {
          const token = localStorage.getItem('company_token')
          if (!token) {
            router.push('/login')
            return
          }

          const response = await fetch(`/api/job/delete/${jobId}`, {
            method: 'DELETE',
            headers: {
              'Content-Type': 'application/json',
              'X-Access-Token': `Bearer ${token}`
            }
          })

          const data = await response.json()

          if (response.ok && data.code === 200) {
            alert('删除职位成功')
            fetchJobList()
          } else {
            alert(data.message || '删除职位失败')
          }
        } catch (error) {
          alert('网络错误，请稍后重试')
        }
      }
    }
    
    // 发布职位
    const handlePublishJob = async () => {
      // 表单验证
      if (!jobForm.value.title || !jobForm.value.title.trim()) {
        alert('请输入职位名称')
        return
      }
      if (!jobForm.value.category || !jobForm.value.category.trim()) {
        alert('请选择职位类别')
        return
      }
      if (!jobForm.value.workCity || !jobForm.value.workCity.trim()) {
        alert('请输入工作城市')
        return
      }
      if (!jobForm.value.salaryMin || jobForm.value.salaryMin <= 0) {
        alert('请输入最低薪资')
        return
      }
      if (!jobForm.value.salaryMax || jobForm.value.salaryMax <= 0) {
        alert('请输入最高薪资')
        return
      }
      if (parseFloat(jobForm.value.salaryMin) > 99999999.99) {
        alert('最低薪资不能超过 99999999.99')
        return
      }
      if (parseFloat(jobForm.value.salaryMax) > 99999999.99) {
        alert('最高薪资不能超过 99999999.99')
        return
      }
      if (parseFloat(jobForm.value.salaryMin) > parseFloat(jobForm.value.salaryMax)) {
        alert('最低薪资不能大于最高薪资')
        return
      }
      if (!jobForm.value.experienceRequired) {
        alert('请选择工作经验要求')
        return
      }
      if (!jobForm.value.educationRequired || !jobForm.value.educationRequired.trim()) {
        alert('请选择学历要求')
        return
      }
      if (!jobForm.value.description || !jobForm.value.description.trim()) {
        alert('请输入职位描述')
        return
      }
      if (!jobForm.value.requirements || !jobForm.value.requirements.trim()) {
        alert('请输入任职要求')
        return
      }

      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const response = await fetch('/api/job/create', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify({
            title: jobForm.value.title.trim(),
            category: jobForm.value.category.trim(),
            workCity: jobForm.value.workCity.trim(),
            salaryMin: parseFloat(jobForm.value.salaryMin),
            salaryMax: parseFloat(jobForm.value.salaryMax),
            salaryUnit: jobForm.value.salaryUnit,
            experienceRequired: jobForm.value.experienceRequired,
            educationRequired: jobForm.value.educationRequired.trim(),
            workType: jobForm.value.workType,
            description: jobForm.value.description.trim(),
            requirements: jobForm.value.requirements.trim()
          })
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert('职位发布成功，等待管理员审核')
          // 重置表单
          jobForm.value = {
            title: '',
            category: '',
            workCity: '',
            salaryMin: '',
            salaryMax: '',
            salaryUnit: '元/月',
            experienceRequired: '',
            educationRequired: '',
            workType: '全职',
            description: '',
            requirements: ''
          }
          // 切换到职位列表页面
          switchSubMenu('job-list')
        } else {
          alert(data.message || '职位发布失败')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      }
    }
    
    // 取消发布职位
    const handleCancelPublish = () => {
      if (confirm('确定要取消发布吗？')) {
        jobForm.value = {
          title: '',
          category: '',
          workCity: '',
          salaryMin: '',
          salaryMax: '',
          salaryUnit: '元/月',
          experienceRequired: '',
          educationRequired: '',
          workType: '全职',
          description: '',
          requirements: ''
        }
      }
    }
    
    // 格式化薪资
    const formatSalary = (min, max, unit) => {
      if (!min && !max) return '-'
      const minStr = min ? min.toLocaleString() : '面议'
      const maxStr = max ? max.toLocaleString() : ''
      return maxStr ? `${minStr}-${maxStr}${unit}` : `${minStr}${unit}`
    }
    
    // 格式化工作经验
    const formatExperience = (experience) => {
      if (experience === null || experience === undefined) return '-'
      if (experience === 0) return '应届生'
      if (experience < 1) return '1年以下'
      return `${experience}年以上`
    }
    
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
    
    // 格式化职位状态
    const formatJobStatus = (status) => {
      const statusMap = {
        0: '待审核',
        1: '已通过',
        2: '不合适',
        3: '已下架'
      }
      return statusMap[status] || '-'
    }
    
    // 获取企业概览数据
    const fetchCompanyOverview = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }

        const response = await fetch('/api/statistics/company-overview', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          companyOverview.value = data.data
        }
      } catch (error) {
      }
    }

    // 获取面试通过率
    const fetchInterviewPassRate = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return

        const response = await fetch('/api/statistics/company/interview-pass-rate', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (response.ok && data.code === 200) {
          interviewPassRate.value = data.data.pass_rate || 0
        }
      } catch (error) {
      }
    }

    // 获取平均招聘周期
    const fetchRecruitmentCycle = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return

        const response = await fetch('/api/statistics/company/recruitment-cycle', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (response.ok && data.code === 200) {
          avgRecruitmentCycle.value = data.data.avg_days || 0
        }
      } catch (error) {
      }
    }

    // 获取招聘漏斗数据
    const fetchRecruitmentFunnel = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return

        const response = await fetch('/api/statistics/company/recruitment-funnel', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (response.ok && data.code === 200) {
          recruitmentFunnelData.value = data.data
          await nextTick()
          initFunnelChart()
        }
      } catch (error) {
      }
    }

    // 初始化招聘漏斗图
    const initFunnelChart = () => {
      if (!funnelChart.value) return
      const chart = echarts.init(funnelChart.value)
      const funnel = recruitmentFunnelData.value

      chart.setOption({
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c}人'
        },
        series: [
          {
            name: '招聘漏斗',
            type: 'funnel',
            left: '10%',
            top: 20,
            bottom: 20,
            width: '80%',
            min: 0,
            max: funnel.total_deliveries || 100,
            minSize: '0%',
            maxSize: '100%',
            sort: 'descending',
            gap: 2,
            label: {
              show: true,
              position: 'inside',
              formatter: '{b}\n{c}人',
              fontSize: 12
            },
            labelLine: {
              show: false
            },
            itemStyle: {
              borderColor: '#fff',
              borderWidth: 1
            },
            emphasis: {
              label: {
                fontSize: 14,
                fontWeight: 'bold'
              }
            },
            data: [
              { value: funnel.viewed || 0, name: '已查看' },
              { value: funnel.passed_screening || 0, name: '通过初筛' },
              { value: funnel.interview || 0, name: '面试中' },
              { value: funnel.hired || 0, name: '已录用' }
            ],
            color: ['#5470c6', '#91cc75', '#fac858', '#ee6666']
          }
        ]
      })

      window.addEventListener('resize', () => chart.resize())
    }

    // 获取简历匹配率
    const fetchResumeMatchRate = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return

        const response = await fetch('/api/statistics/company/resume-match-rate', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (response.ok && data.code === 200) {
          resumeMatchRateData.value = data.data || []
          await nextTick()
          initMatchRateChart()
        }
      } catch (error) {
      }
    }

    // 初始化简历匹配率图
    const initMatchRateChart = () => {
      if (!matchRateChart.value) return
      const chart = echarts.init(matchRateChart.value)

      const chartData = resumeMatchRateData.value.map(item => ({
        name: item.position_title,
        value: parseFloat(item.match_rate) || 0,
        deliveryCount: item.delivery_count
      }))

      chart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' },
          formatter: function(params) {
            const data = params[0]
            const detail = resumeMatchRateData.value.find(item => item.position_title === data.name)
            return `${data.name}<br/>匹配率: ${data.value}%<br/>投递数: ${detail ? detail.delivery_count : 0}`
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          max: 100,
          axisLabel: {
            formatter: '{value}%'
          }
        },
        yAxis: {
          type: 'category',
          data: chartData.map(item => item.name).slice(0, 5),
          axisLabel: {
            interval: 0,
            rotate: 0,
            fontSize: 10
          }
        },
        series: [
          {
            name: '匹配率',
            type: 'bar',
            data: chartData.map(item => item.value).slice(0, 5),
            barWidth: '60%',
            itemStyle: {
              color: function(params) {
                const value = params.value
                if (value >= 80) return '#52c41a'
                if (value >= 50) return '#faad14'
                return '#ff4d4f'
              },
              borderRadius: [0, 4, 4, 0]
            },
            label: {
              show: true,
              position: 'right',
              formatter: '{c}%',
              fontSize: 10
            }
          }
        ]
      })

      window.addEventListener('resize', () => chart.resize())
    }

    // 获取招聘转化趋势
    const fetchRecruitmentConversion = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) return

        const response = await fetch('/api/statistics/company/recruitment-conversion', {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          }
        })

        const data = await response.json()
        if (response.ok && data.code === 200) {
          recruitmentConversionData.value = data.data || []
          await nextTick()
          initConversionChart()
        }
      } catch (error) {
      }
    }

    // 初始化招聘转化趋势图
    const initConversionChart = () => {
      if (!conversionChart.value) return
      const chart = echarts.init(conversionChart.value)

      const months = recruitmentConversionData.value.map(item => item.month).reverse()
      const viewRate = recruitmentConversionData.value.map(item => parseFloat(item.view_rate) || 0).reverse()
      const screeningRate = recruitmentConversionData.value.map(item => parseFloat(item.screening_rate) || 0).reverse()
      const interviewRate = recruitmentConversionData.value.map(item => parseFloat(item.interview_rate) || 0).reverse()
      const hireRate = recruitmentConversionData.value.map(item => parseFloat(item.hire_rate) || 0).reverse()

      chart.setOption({
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'cross' }
        },
        legend: {
          data: ['查看率', '初筛通过率', '面试率', '录用率'],
          bottom: 0
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '15%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: months,
          boundaryGap: false
        },
        yAxis: {
          type: 'value',
          max: 100,
          axisLabel: {
            formatter: '{value}%'
          }
        },
        series: [
          {
            name: '查看率',
            type: 'line',
            data: viewRate,
            smooth: true,
            lineStyle: { width: 2 },
            itemStyle: { color: '#5470c6' }
          },
          {
            name: '初筛通过率',
            type: 'line',
            data: screeningRate,
            smooth: true,
            lineStyle: { width: 2 },
            itemStyle: { color: '#91cc75' }
          },
          {
            name: '面试率',
            type: 'line',
            data: interviewRate,
            smooth: true,
            lineStyle: { width: 2 },
            itemStyle: { color: '#fac858' }
          },
          {
            name: '录用率',
            type: 'line',
            data: hireRate,
            smooth: true,
            lineStyle: { width: 2 },
            itemStyle: { color: '#ee6666' }
          }
        ]
      })

      window.addEventListener('resize', () => chart.resize())
    }
    
    // 获取岗位投递热度统计
    const fetchJobPopularity = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        const response = await fetch('/api/statistics/company-job-popularity', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const data = await response.json()
        
        if (response.ok && data.code === 200) {
          await nextTick()
          if (popularityChart.value) {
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
        }
      } catch (error) {
      }
    }
    
    // 获取近一个月投递走势
    const fetchDeliveryTrend = async () => {
      try {
        const token = localStorage.getItem('company_token')
        if (!token) {
          router.push('/login')
          return
        }
        
        const response = await fetch('/api/statistics/company-delivery-trend', {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          }
        })
        
        const data = await response.json()
        
        if (response.ok && data.code === 200) {
          await nextTick()
          if (trendChart.value) {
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
                lineStyle: {
                  width: 2
                }
              }
            ]
          })
          
          window.addEventListener('resize', () => chart.resize())
          }
        }
      } catch (error) {
      }
    }
    
    const initWebSocket = () => {
      const token = localStorage.getItem('company_token')
      if (!token) {
        return
      }

      WebSocketService.connect(token, 'company')
      WebSocketService.onMessage(handleWebSocketMessage)
    }

    const handleWebSocketMessage = (message) => {
      if (message.type === 'message') {
        if (currentChat.value && 
            currentChat.value.userId === message.senderId &&
            currentChat.value.jobId === message.jobId) {
          
          chatMessages.value.push({
            role: 'user',
            content: message.content,
            timestamp: message.createTime,
            senderAvatar: message.senderAvatar
          })
          nextTick(() => scrollToBottom())
        } else {
          fetchMessageList()
        }
      }
    }

    // 组件挂载时获取企业信息
    onMounted(() => {
      fetchCompanyInfo()
      fetchCompanyOverview()
      fetchJobPopularity()
      fetchDeliveryTrend()
      fetchInterviewPassRate()
      fetchRecruitmentCycle()
      fetchRecruitmentFunnel()
      fetchResumeMatchRate()
      fetchRecruitmentConversion()
      initWebSocket()
      loadPassedScreeningFromStorage()
    })

    onUnmounted(() => {
      WebSocketService.disconnect()
    })
    
    return {
      showDropdown,
      activeMenu,
      activeSubMenu,
      expandedMenus,
      pageTitle,
      switchMenu,
      switchSubMenu,
      toggleSubMenu,
      logout,
      passwordForm,
      passwordErrors,
      validatePasswordField,
      submitChangePassword,
      profileForm,
      dropdownOptions,
      handleLogoUpload,
      companyOverview,
      interviewPassRate,
      avgRecruitmentCycle,
      popularityChart,
      trendChart,
      funnelChart,
      matchRateChart,
      conversionChart,
      jobList,
      jobLoading,
      jobErrorMessage,
      jobSearchType,
      jobSearchKeyword,
      jobCurrentPage,
      jobPageSize,
      totalJobs,
      fetchJobList,
      handleJobSearch,
      handleJobReset,
      handleJobPageChange,
      handleJobEdit,
      handleJobDelete,
      showEditJobModal,
      currentEditingJobId,
      editJobForm,
      closeEditJobModal,
      saveEditJob,
      handlePublishJob,
      handleCancelPublish,
      jobForm,
      formatSalary,
      formatExperience,
      formatDateTime,
      formatJobStatus,
      jobResumeList,
      jobResumeLoading,
      jobResumeErrorMessage,
      expandedJobs,
      fetchJobResumeList,
      toggleJobExpansion,
      showMatchWeightModal,
      currentMatchPositionId,
      matchWeightForm,
      weightOptions,
      displayLimit,
      displayLimitOptions,
      totalWeight,
      openMatchWeightModal,
      closeMatchWeightModal,
      confirmMatchWeight,
      sortByMatchScore,
      loadJobDeliveriesWithMatch,
      loadJobDeliveries,
      getMatchScoreClass,
      formatDeliveryStatus,
      getStatusClass,
      viewResume,
      closeResumeModal,
      showResumeModal,
      currentResume,
      formatResumeSalary,
      getResumeFileName,
      openAttachment,
      handleInterested,
      handleSuitable,
      handleUnsuitable,
      handleSuitableFromTalentPool,
      handleUnsuitableFromTalentPool,
      handleInterviewing,
      handleHired,
      saveProfile,
      fetchCompanyInfo,
      resumeAnalyticsData,
      allDeliveries,
      resumeAnalyticsLoading,
      resumeAnalyticsErrorMessage,
      resumeAnalyticsCurrentPage,
      resumeAnalyticsPageSize,
      totalResumeAnalytics,
      fetchResumeAnalytics,
      handleResumeAnalyticsPageChange,
      passedInitialScreening,
      passedScreeningLoading,
      passedScreeningErrorMessage,
      groupedPassedScreening,
      interestedResumes,
      groupedInterestedResumes,
      loadInterestedResumesFromStorage,
      interviewingRecords,
      interviewingLoading,
      interviewingErrorMessage,
      fetchInterviewingRecords,
      hiredRecords,
      hiredLoading,
      hiredErrorMessage,
      fetchHiredRecords,
      popularityChart,
      trendChart,
      companyOverview,
      chatList,
      chatListLoading,
      chatListError,
      chatModalVisible,
      currentChat,
      chatMessages,
      chatInput,
      chatSending,
      chatMessagesRef,
      fetchChatList,
      formatChatTime,
      openChat,
      closeChatModal,
      formatMessageTime,
      isSentByMe,
      scrollToBottom,
      handleChatSend
    }
  }
}
</script>

<style scoped>
.company-dashboard {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航栏样式 */
.top-navbar {
  height: 60px;
  background-color: #1976d2;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  color: white;
  z-index: 1000;
  flex-shrink: 0;
}

.navbar-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
  max-width: 100%;
  margin: 0 auto;
}

.logo-section {
  display: flex;
  align-items: center;
}

.logo-img {
  width: 40px;
  height: 40px;
  margin-right: 10px;
}

.logo-section h2 {
  margin: 0;
  font-size: 1.2rem;
  color: white;
}

.user-section {
  position: relative;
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
  object-fit: contain;
}

.user-name {
  font-size: 0.9rem;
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

/* 主体内容区域样式 */
.dashboard-body {
  display: flex;
  flex: 1;
  overflow: hidden;
}

/* 侧边栏样式 */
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

/* 主内容区域样式 */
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

/* 表单相关样式 */
.profile-form {
  max-width: 600px;
  padding: 0;
}

/* 头像部分样式 */
.profile-avatar {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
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
  object-fit: contain;
}

.avatar-upload-container {
  position: relative;
  display: inline-block;
}

.avatar-upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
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
  border-radius: 4px;
}

/* 表单组样式 */
.form-group {
  margin-bottom: 15px;
  display: flex;
  flex-direction: row;
  align-items: flex-start;
  flex-wrap: wrap;
}

.form-group.full-width {
  flex-direction: column;
  align-items: stretch;
}

.form-group label {
  width: 80px;
  font-weight: 500;
  margin-right: 15px;
  color: #333;
  flex-shrink: 0;
  text-align: right;
}

.form-group.full-width label {
  width: auto;
  margin-right: 0;
  margin-bottom: 10px;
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
  min-width: 250px;
}

.profile-input[readonly] {
  background-color: #f5f5f5;
  cursor: not-allowed;
}

.profile-textarea {
  resize: vertical;
  min-height: 100px;
  flex: 1;
}

.error-message {
  color: #e74c3c;
  font-size: 0.8rem;
  margin-top: 5px;
  flex-basis: 100%;
  margin-left: 95px;
}

.form-actions {
  margin-top: 30px;
  margin-left: 95px;
  display: flex;
  justify-content: flex-start;
}

.save-btn {
  background-color: #1976d2;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s ease;
}

.save-btn:hover {
  background-color: #1565c0;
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
  cursor: pointer;
  font-size: 0.95rem;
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
  cursor: pointer;
  font-size: 0.95rem;
  transition: background-color 0.3s ease;
}

.reset-btn:hover {
  background-color: #5a6268;
}

/* 列表表格容器样式 */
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

/* 操作列样式 */
.action-column {
  width: 100px;
  text-align: center;
}

.edit-btn {
  padding: 4px 8px;
  background-color: #28a745;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: background-color 0.3s ease;
  margin-right: 5px;
}

.edit-btn:hover {
  background-color: #218838;
}

.delete-btn {
  padding: 4px 8px;
  background-color: #dc3545;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: background-color 0.3s ease;
}

.delete-btn:hover {
  background-color: #c82333;
}

/* 加载状态样式 */
.loading-indicator {
  text-align: center;
  padding: 50px 0;
  color: #6c757d;
  font-size: 1.1rem;
}

/* 无数据样式 */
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

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 100%;
    height: auto;
    position: relative;
    top: 0;
    left: 0;
    right: 0;
    bottom: auto;
  }
  
  .main-content {
    margin-left: 0;
    margin-top: 0;
    padding: 10px;
  }
  
  .dashboard-body {
    flex-direction: column;
  }
  
  .navbar-content {
    padding: 0 10px;
  }
  
  .logo-section h2 {
    font-size: 1rem;
  }
  
  .dashboard-stats {
    grid-template-columns: 1fr;
  }
  
  .search-section {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-inputs {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: auto;
  }
  
  .action-buttons {
    justify-content: center;
    margin-top: 10px;
  }
}

/* 统计卡片样式 */
.stats-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  flex: 1;
  background: white;
  border-radius: 8px;
  padding: 20px;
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
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 60px;
  height: 60px;
  background: #e3f2fd;
  border-radius: 12px;
}

.stat-icon-img {
  width: 36px;
  height: 36px;
  object-fit: contain;
}

.stat-info {
  flex: 1;
}

.stat-info h3 {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.stat-number {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

/* 图表容器样式 */
.charts-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-item {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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

/* 图表行样式 */
.charts-row {
  display: flex;
  gap: 20px;
  margin-top: 20px;
}

.half-width {
  flex: 1;
}

.full-width {
  flex: 1;
}

/* 高亮统计卡片样式 */
.stat-card.highlight {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card.highlight .stat-info h3 {
  color: #fff;
}

.stat-card.highlight .stat-number {
  color: #fff;
}

.stat-card.highlight .stat-icon {
  background: rgba(255, 255, 255, 0.2);
}

/* 岗位简历样式 */
.resume-list-content {
  padding: 20px;
}

.job-resume-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

/* 简历复筛样式 */
.resume-filter-content {
  padding: 20px;
}

/* 面试安排样式 */
.interview-schedule-content {
  padding: 20px;
}

/* 面试记录样式 */
.interview-records-content {
  padding: 20px;
}

/* 简历统计样式 */
.resume-analytics-content {
  padding: 15px;
}

.analytics-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.analytics-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.analytics-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.card-icon {
  font-size: 48px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e3f2fd;
  border-radius: 12px;
  flex-shrink: 0;
}

.card-icon-img {
  width: 40px;
  height: 40px;
  object-fit: contain;
}

.card-content {
  flex: 1;
}

.card-label {
  font-size: 14px;
  color: #718096;
  margin-bottom: 8px;
}

.card-value {
  font-size: 32px;
  font-weight: 700;
  color: #2d3748;
}

.all-deliveries-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.all-deliveries-section h3 {
  margin: 0 0 20px 0;
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
}

.deliveries-table-container {
  overflow-x: auto;
}

.deliveries-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 10px;
}

.deliveries-table thead {
  background: #f7fafc;
}

.deliveries-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: #4a5568;
  border-bottom: 2px solid #e2e8f0;
  font-size: 14px;
}

.deliveries-table tbody tr {
  border-bottom: 1px solid #e2e8f0;
  transition: background-color 0.2s;
}

.deliveries-table tbody tr:hover {
  background-color: #f7fafc;
}

.deliveries-table td {
  padding: 12px 16px;
  font-size: 14px;
  color: #4a5568;
}

.status-pending {
  color: #f59e0b;
  background: #fffbeb0;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-interested {
  color: #3b82f6;
  background: #dbeafe;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-suitable {
  color: #10b981;
  background: #d1fae5;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-interviewing {
  color: #8b5cf6;
  background: #ede9fe;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-hired {
  color: #059669;
  background: #d1fae5;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-unsuitable {
  color: #ef4444;
  background: #fee2e2;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.pagination-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 16px 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.pagination-info {
  font-size: 14px;
  color: #666;
}

.pagination-controls {
  display: flex;
  gap: 8px;
}

.pagination-section .page-btn {
  padding: 6px 12px;
  background-color: white;
  color: #1976d2;
  border: 1px solid #dee2e6;
  border-radius: 4px;
  font-size: 0.95rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.pagination-section .page-btn:hover:not(:disabled) {
  background-color: #e3f2fd;
  border-color: #1976d2;
}

.pagination-section .page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.job-resume-item {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.3s ease;
  border-left: 4px solid transparent;
}

.job-resume-item:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 24px;
  cursor: pointer;
  background: white;
  transition: all 0.3s ease;
  border-bottom: 1px solid #f0f0f0;
}

.job-header:hover {
  background-color: #f8f9fa;
}

/* 智能筛选卡片样式 */
.resume-list-content .job-resume-item {
  border-left-color: #4285f4;
}

.resume-list-content .job-header {
  background: linear-gradient(135deg, #f8f9ff 0%, #ffffff 100%);
}

/* 简历复筛卡片样式 */
.resume-filter-content .job-resume-item {
  border-left-color: #34a853;
}

/* 英才智库卡片样式 */
.talent-pool-content .job-resume-item {
  border-left-color: #fb8c00;
}

.talent-pool-content .job-header {
  background: linear-gradient(135deg, #fff8e1 0%, #ffffff 100%);
}

.talent-pool-content .job-detail-item {
  background: #fff3e0;
  color: #e65100;
  border: 1px solid #ffcc80;
}

.talent-pool-content .job-detail-item:hover {
  background: #ffe0b2;
  transform: translateY(-1px);
}

.talent-pool-content .job-detail-item.delivery-count {
  background: #ffe0b2;
}

.resume-filter-content .job-header {
  background: linear-gradient(135deg, #f6fff8 0%, #ffffff 100%);
}

/* 面试安排卡片样式 */
.interview-schedule-content .job-resume-item {
  border-left-color: #fbbc05;
}

.interview-schedule-content .job-header {
  background: linear-gradient(135deg, #fffef7 0%, #ffffff 100%);
}

/* 面试记录卡片样式 */
.interview-records-content .job-resume-item {
  border-left-color: #ea4335;
}

.interview-records-content .job-header {
  background: linear-gradient(135deg, #fff8f8 0%, #ffffff 100%);
}

.job-info h3 {
  margin: 0 0 10px 0;
  font-size: 18px;
  color: #333;
  font-weight: 500;
}

.job-details {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.job-detail-item {
  font-size: 14px;
  color: #666;
  padding: 6px 12px;
  background: #f0f0f0;
  border-radius: 16px;
  transition: all 0.3s ease;
}

/* 智能筛选卡片的标签样式 */
.resume-list-content .job-detail-item {
  background: #e3f2fd;
  color: #1976d2;
  border: 1px solid #bbdefb;
}

.resume-list-content .job-detail-item:hover {
  background: #bbdefb;
  transform: translateY(-1px);
}

.job-detail-item.delivery-count {
  background: #e3f2fd;
  color: #1976d2;
  font-weight: 500;
  border: 1px solid #bbdefb;
}

/* 智能筛选卡片的投递数标签样式 */
.resume-list-content .job-detail-item.delivery-count {
  background: #bbdefb;
  font-weight: 600;
}

/* 简历复筛卡片的标签样式 */
.resume-filter-content .job-detail-item {
  background: #e8f5e8;
  color: #2e7d32;
  border: 1px solid #c8e6c9;
}

.resume-filter-content .job-detail-item:hover {
  background: #c8e6c9;
  transform: translateY(-1px);
}

.resume-filter-content .job-detail-item.delivery-count {
  background: #c8e6c9;
  font-weight: 600;
  color: #2e7d32;
  border: 1px solid #a5d6a7;
}

/* 面试安排卡片的标签样式 */
.interview-schedule-content .job-detail-item {
  background: #fff8e1;
  color: #ef6c00;
  border: 1px solid #ffecb3;
}

.interview-schedule-content .job-detail-item:hover {
  background: #ffecb3;
  transform: translateY(-1px);
}

.interview-schedule-content .job-detail-item.delivery-count {
  background: #ffecb3;
  font-weight: 600;
  color: #ef6c00;
  border: 1px solid #ffe082;
}

/* 面试记录卡片的标签样式 */
.interview-records-content .job-detail-item {
  background: #ffebee;
  color: #c62828;
  border: 1px solid #ffcdd2;
}

.interview-records-content .job-detail-item:hover {
  background: #ffcdd2;
  transform: translateY(-1px);
}

.interview-records-content .job-detail-item.delivery-count {
  background: #ffcdd2;
  font-weight: 600;
  color: #c62828;
  border: 1px solid #ef9a9a;
}

.job-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.match-sort-btn {
  background: #2196f3;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.match-sort-btn:hover {
  background: #1976d2;
}

.expand-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #f0f0f0;
  transition: transform 0.3s, background-color 0.3s;
}

.expand-icon:hover {
  background: #e0e0e0;
}

.expand-icon.expanded {
  /* 使用不同的图标表示展开和合上状态，无需旋转 */
}

.expand-icon .arrow {
  width: 16px;
  height: 16px;
  display: block;
  background-size: contain;
  background-repeat: no-repeat;
  background-position: center;
  background-image: url('/heshangjiantou.png');
  transition: transform 0.3s;
}

.expand-icon.expanded .arrow {
  background-image: url('/zhankaijiantou.png');
}

.expand-icon:hover .arrow {
  transform: scale(1.1);
}

.delivery-records {
  padding: 0 20px 20px 20px;
  border-top: 1px solid #e0e0e0;
}

.delivery-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
}

.delivery-table thead {
  background: #f5f5f5;
}

.delivery-table th {
  padding: 12px;
  text-align: left;
  font-weight: 500;
  color: #333;
  font-size: 14px;
  border-bottom: 2px solid #e0e0e0;
}

.delivery-table td {
  padding: 12px;
  border-bottom: 1px solid #e0e0e0;
  font-size: 14px;
  color: #666;
}

.delivery-table tbody tr:hover {
  background-color: #f9f9f9;
}

.delivery-table .action-column {
  width: 80px;
  text-align: center;
}

.view-btn {
  background: #2196f3;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.view-btn:hover {
  background: #1976d2;
}

.resume-link {
  color: #2196f3;
  cursor: pointer;
  text-decoration: underline;
  font-weight: 500;
}

.resume-link:hover {
  color: #1976d2;
}

.btn-icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.no-delivery-records {
  text-align: center;
  padding: 30px;
  color: #999;
  font-size: 14px;
}

.match-score-cell {
  min-width: 150px;
  vertical-align: top;
}

.match-score {
  display: inline-block;
  min-width: 120px;
  font-size: 14px;
  font-weight: 500;
  padding: 4px 10px;
  border-radius: 4px;
  margin-bottom: 4px;
}

.match-score.match-high {
  background: #e8f5e9;
  color: #2e7d32;
}

.match-score.match-medium {
  background: #fff3e0;
  color: #ef6c00;
}

.match-score.match-low {
  background: #ffebee;
  color: #c62828;
}

.match-reason {
  font-size: 12px;
  color: #999;
  line-height: 1.4;
  margin-top: 4px;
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
  font-size: 15px;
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

.operation-cell {
  display: flex;
  gap: 8px;
  align-items: center;
}

.btn-interested {
  background: #FF9800;
  color: white;
  border: none;
  padding: 6px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.btn-interested:hover {
  background: #F57C00;
}

.btn-suitable {
  background: #4CAF50;
  color: white;
  border: none;
  padding: 6px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.btn-suitable:hover {
  background: #45a049;
}

.btn-unsuitable {
  background: #f44336;
  color: white;
  border: none;
  padding: 6px 16px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}

.btn-unsuitable:hover {
  background: #da190b;
}

.message-list-content {
  padding: 0;
  width: 100%;
  box-sizing: border-box;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin: 0 auto;
  max-width: 1600px;
  min-height: auto;
  height: auto;
}

.message-list-container {
  width: 100%;
  margin: 0 auto;
  padding: 0;
}

.message-list {
  display: flex;
  flex-direction: column;
  width: 100%;
  gap: 0;
  padding: 0;
  min-height: auto;
  height: auto;
}

.message-list .message-item {
  display: flex;
  align-items: center;
  padding: 24px 32px;
  background: white;
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  width: 100%;
  box-sizing: border-box;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(0, 0, 0, 0.05);
  margin-bottom: 0;
  max-width: 100%;
  margin-left: auto;
  margin-right: auto;
}

.message-list .message-item:hover {
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}



.message-list .message-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  overflow: hidden;
  margin-right: 24px;
  flex-shrink: 0;
  border: 3px solid linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
  box-shadow: 0 6px 16px rgba(100, 181, 246, 0.3);
}

.message-list .message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-list .message-info {
  flex: 1;
  min-width: 0;
  max-width: 100%;
}

.message-list .message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  width: 100%;
  flex-wrap: nowrap;
  gap: 16px;
}

.message-list .message-name {
  font-size: 18px;
  font-weight: 600;
  color: #2d3748;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 300px;
}

.message-list .message-header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.message-list .message-time {
  font-size: 14px;
  color: #718096;
  flex-shrink: 0;
  font-weight: 500;
}

.message-list .message-preview {
  font-size: 16px;
  color: #4a5568;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
  line-height: 1.6;
  margin-top: 8px;
}

.message-list .message-badge {
  background: linear-gradient(135deg, #f44336 0%, #d32f2f 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(244, 67, 54, 0.4);
  min-width: 24px;
  text-align: center;
  flex-shrink: 0;
  margin-left: 8px;
}

.chat-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.chat-modal {
  width: 800px;
  max-width: 90vw;
  height: 600px;
  max-height: 90vh;
  background: white;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.chat-modal-header {
  background: linear-gradient(135deg, #1976d2 0%, #1565c0 100%);
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e0e0e0;
}

.chat-modal-title {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.chat-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid white;
}

.chat-company-logo {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid white;
}

.chat-title-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chat-name {
  font-size: 16px;
  font-weight: 600;
}

.chat-status {
  font-size: 12px;
  opacity: 0.9;
}

.chat-modal-close {
  background: none;
  border: none;
  color: white;
  font-size: 28px;
  cursor: pointer;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background-color 0.3s;
}

.chat-modal-close:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.chat-modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f5f5;
}

.chat-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
}

.chat-empty-icon {
  font-size: 60px;
  margin-bottom: 20px;
  opacity: 0.5;
}

.chat-empty p {
  font-size: 16px;
  margin: 0;
}

.chat-messages {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-item {
  display: flex;
  gap: 12px;
  max-width: 70%;
}

.message-item.message-sent {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-item.message-received {
  align-self: flex-start;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  flex-shrink: 0;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-bubble {
  background: white;
  border-radius: 12px;
  padding: 12px 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.chat-modal-body .chat-messages .message-item.message-sent .message-bubble {
  background: linear-gradient(135deg, #64b5f6 0%, #42a5f5 100%);
  color: white;
}

.message-content {
  font-size: 14px;
  line-height: 1.5;
  word-wrap: break-word;
}

.message-time {
  font-size: 11px;
  margin-top: 4px;
  opacity: 0.7;
}

.chat-modal-footer {
  padding: 20px;
  border-top: 1px solid #e0e0e0;
  background-color: white;
}

.chat-input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  width: 100%;
}

.chat-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  resize: none;
  min-height: 44px;
  max-height: 120px;
  font-family: inherit;
}

.chat-input:focus {
  outline: none;
  border-color: #1976d2;
}

.chat-send-btn {
  padding: 12px 24px;
  background-color: #1976d2;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.3s;
  white-space: nowrap;
}

.chat-send-btn:hover:not(:disabled) {
  background-color: #1565c0;
}

.chat-send-btn:disabled {
  background-color: #bdbdbd;
  cursor: not-allowed;
}

/* 权重配置弹窗样式 */
.weight-modal-content {
  width: 600px;
  max-width: 90vw;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.weight-modal-content .modal-header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  padding: 24px 28px;
}

.weight-modal-content .modal-header h3 {
  color: #1a73e8;
  font-size: 18px;
  font-weight: 600;
}

.weight-modal-content .close-button {
  color: #999;
  font-size: 28px;
  width: 32px;
  height: 32px;
  border-radius: 6px;
  transition: all 0.2s;
}

.weight-modal-content .close-button:hover {
  background-color: #f5f5f5;
  color: #666;
}

.weight-modal-content .modal-body {
  padding: 28px;
  background: #fff;
}

.weight-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.weight-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0;
  background: transparent;
}

.weight-label {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  flex: 1;
}

.weight-select {
  width: 100px;
  padding: 8px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #333;
  background: white;
  cursor: pointer;
  transition: all 0.2s;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='10' height='10' viewBox='0 0 10 10'%3E%3Cpath fill='%23666' d='M5 7L1 3h8z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 10px center;
  padding-right: 28px;
}

.weight-select:hover {
  border-color: #40a9ff;
}

.weight-select:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.1);
}

.weight-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 0;
  background: transparent;
  border-radius: 0;
  margin-top: 16px;
  border: none;
}

.summary-label {
  font-size: 14px;
  font-weight: 500;
  color: #666;
}

.summary-value {
  font-size: 18px;
  font-weight: 600;
  padding: 0;
  border-radius: 0;
  min-width: 50px;
  text-align: center;
}

.summary-value.valid {
  background: transparent;
  color: #1890ff;
  border: none;
}

.summary-value.invalid {
  background: transparent;
  color: #ff4d4f;
  border: none;
}

.summary-error {
  font-size: 13px;
  color: #ff4d4f;
  font-weight: 500;
}

.weight-modal-content .modal-footer {
  background: #fff;
  border-top: 1px solid #e8e8e8;
  padding: 16px 28px;
  gap: 12px;
}

.weight-modal-content .btn-secondary {
  background: #fff;
  color: #666;
  border: 1px solid #d9d9d9;
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.weight-modal-content .btn-secondary:hover {
  border-color: #40a9ff;
  color: #1890ff;
}

.weight-modal-content .btn-primary {
  background: #1890ff;
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.weight-modal-content .btn-primary:hover:not(:disabled) {
  background: #40a9ff;
}

.weight-modal-content .btn-primary:disabled {
  background: #d9d9d9;
  cursor: not-allowed;
}

/* 编辑职位模态框样式 */
.job-modal-content {
  width: 90%;
  max-width: 1000px;
  max-height: 95vh;
}

.job-modal-content .modal-body {
  padding: 30px;
  overflow-y: auto;
  flex: 1;
}

.job-modal-content .profile-form {
  width: 100%;
}

.job-modal-content .form-group {
  margin-bottom: 20px;
}

.job-modal-content .form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.job-modal-content .profile-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.job-modal-content .profile-input:focus {
  outline: none;
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.job-modal-content .profile-textarea {
  resize: vertical;
  min-height: 120px;
}

.job-modal-content .required::after {
  content: '*';
  color: #f5222d;
  margin-left: 4px;
}

.job-modal-content .modal-footer {
  padding: 20px 30px;
  border-top: 1px solid #e0e0e0;
  background: #f5f5f5;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.job-modal-content .btn-secondary {
  padding: 10px 20px;
  background-color: #f5f5f5;
  color: #333;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.job-modal-content .btn-secondary:hover {
  border-color: #40a9ff;
  color: #1890ff;
}

.job-modal-content .btn-primary {
  background: #1890ff;
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.job-modal-content .btn-primary:hover {
  background: #40a9ff;
}

</style>