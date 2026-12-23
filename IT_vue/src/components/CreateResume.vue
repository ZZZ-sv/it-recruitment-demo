<template>
  <div class="create-resume-page">
    <TopNavbar :current-menu="activeMenu" @menu-change="switchMenu" />

    <div class="resume-container">
      <div class="resume-content">
        <div class="page-title">
          {{ isEdit ? '简历编辑' : '简历创建' }}
        </div>

        <div class="form-section">
          <div class="form-row">
            <div class="form-item">
              <label class="form-label">简历名称：</label>
              <input type="text" class="form-input" placeholder="请输入简历名称" v-model="resumeForm.resumeName" />
            </div>
            <div class="form-item">
              <label class="form-label label-right-align">姓名：</label>
              <input type="text" class="form-input" placeholder="请输入姓名" v-model="resumeForm.name" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-item">
              <label class="form-label">期望薪资：</label>
              <select class="form-select" v-model="resumeForm.expectedSalary" @change="handleSalaryChange">
                <option value="">请选择你的期望薪资</option>
                <option value="5k以下">5k以下</option>
                <option value="5k-10k">5k-10k</option>
                <option value="10k-15k">10k-15k</option>
                <option value="15k-20k">15k-20k</option>
                <option value="20k-30k">20k-30k</option>
                <option value="30k以上">30k以上</option>
              </select>
            </div>
            <div class="form-item">
              <label class="form-label label-right-align">性别：</label>
              <select class="form-select" v-model="resumeForm.gender">
                <option value="">请选择您的性别</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>
            </div>
          </div>

          <div class="form-row">
            <div class="form-item">
              <label class="form-label">工作经验：</label>
              <select class="form-select" v-model="resumeForm.workExperienceYears">
                <option value="">请选择工作经验</option>
                <option value="应届生">应届生</option>
                <option value="1年以下">1年以下</option>
                <option value="1-3年">1-3年</option>
                <option value="3-5年">3-5年</option>
                <option value="5-10年">5-10年</option>
                <option value="10年以上">10年以上</option>
              </select>
            </div>
            <div class="form-item">
              <label class="form-label label-right-align">学历：</label>
              <select class="form-select" v-model="resumeForm.education">
                <option value="">请选择您的学历</option>
                <option value="高中及以下">高中及以下</option>
                <option value="大专">大专</option>
                <option value="本科">本科</option>
                <option value="硕士">硕士</option>
                <option value="博士">博士</option>
              </select>
            </div>
          </div>

          <div class="form-row">
            <div class="form-item">
              <label class="form-label">联系电话：</label>
              <input type="text" class="form-input" placeholder="请输入联系电话" v-model="resumeForm.phone" />
            </div>
            <div class="form-item">
              <label class="form-label label-right-align">邮箱：</label>
              <input type="text" class="form-input" placeholder="请输入联系邮箱" v-model="resumeForm.email" />
            </div>
          </div>

          <div class="form-row-full">
            <div class="form-item-full">
              <label class="form-label">技能（用逗号分隔）：</label>
              <textarea class="form-textarea" placeholder="例如：Java, Python, MySQL, Vue.js" v-model="resumeForm.skills"></textarea>
            </div>
          </div>
        </div>

        <div class="function-buttons">
          <div class="education-section">
            <div class="section-header">
              <div class="section-title">教育经历</div>
              <button class="plus-button" @click="addEducationExperience" title="添加教育经历">+</button>
            </div>
            
            <div class="saved-education-list" v-if="savedEducationList.length > 0">
              <div class="saved-education-card" v-for="(edu, index) in savedEducationList" :key="index">
                <div class="card-header">
                  <div class="title-prefix"></div>
                  <div class="card-title">教育经历：</div>
                  <div class="card-time">{{ edu.enrollmentDate }}-{{ edu.graduationDate }}</div>
                  <div class="card-school">{{ edu.schoolName }} {{ edu.majorName }}（{{ edu.educationLevel }}）</div>
                  <div class="card-actions">
                    <button class="action-btn edit-btn" @click="editEducation(index)" title="编辑">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M2 12L4 14L14 4L12 2L2 12Z" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                        <path d="M10 6L14 2" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                    <button class="action-btn delete-btn" @click="deleteSavedEducation(index)" title="删除">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M4 4L12 12M12 4L4 12" stroke="#f44336" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                  </div>
                </div>
                <div class="card-content">
                  <div class="card-label">主修课程：</div>
                  <div class="card-text">{{ edu.majorCourses }}</div>
                </div>
              </div>
            </div>

            <div class="education-form" v-for="(edu, index) in educationList" :key="index">
              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">学校名称：</label>
                  <input type="text" class="form-input" placeholder="请输入学校名称" v-model="edu.schoolName" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">专业名称：</label>
                  <input type="text" class="form-input" placeholder="请输入专业名称" v-model="edu.majorName" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">选择学历：</label>
                  <select class="form-select" v-model="edu.educationLevel">
                    <option value="">请选择您的学历</option>
                    <option value="高中及以下">高中及以下</option>
                    <option value="大专">大专</option>
                    <option value="本科">本科</option>
                    <option value="硕士">硕士</option>
                    <option value="博士">博士</option>
                  </select>
                </div>
              </div>

              <div class="form-row">
                <div class="form-item-full">
                  <label class="form-label">入学时间：</label>
                  <input type="date" class="form-input date-picker" v-model="edu.enrollmentDate" />
                </div>
                <div class="form-item-full">
                  <label class="form-label">毕业时间：</label>
                  <input type="date" class="form-input date-picker" v-model="edu.graduationDate" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">主修课程：</label>
                  <textarea class="form-textarea" placeholder="请填写主修课程" v-model="edu.majorCourses"></textarea>
                </div>
              </div>

              <div class="bottom-buttons">
                <button class="btn btn-cancel" @click="removeEducationExperience(index)" v-if="educationList.length > 1 || isEdit">删除</button>
                <button class="btn btn-cancel-section" @click="cancelEducationExperience(index)">取消</button>
                <button class="btn btn-save-section" @click="saveEducationExperience(index)">保存</button>
              </div>
            </div>
          </div>

          <div class="work-section">
            <div class="section-header">
              <div class="section-title">工作经历</div>
              <button class="plus-button" @click="addWorkExperience" title="添加工作经历">+</button>
            </div>
            
            <div class="saved-work-list" v-if="savedWorkList.length > 0">
              <div class="saved-work-card" v-for="(work, index) in savedWorkList" :key="index">
                <div class="card-header">
                  <div class="title-prefix"></div>
                  <div class="card-title">工作经历：</div>
                  <div class="card-time">{{ work.workEntryDate }}-{{ work.workDepartureDate }}</div>
                  <div class="card-company">{{ work.workCompanyName }} {{ work.workPositionName }}</div>
                  <div class="card-actions">
                    <button class="action-btn edit-btn" @click="editWork(index)" title="编辑">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M2 12L4 14L14 4L12 2L2 12Z" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                        <path d="M10 6L14 2" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                    <button class="action-btn delete-btn" @click="deleteSavedWork(index)" title="删除">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M4 4L12 12M12 4L4 12" stroke="#f44336" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                  </div>
                </div>
                <div class="card-content">
                  <div class="card-label">工作描述：</div>
                  <div class="card-text">{{ work.workDescription }}</div>
                </div>
              </div>
            </div>
            
            <div class="work-form" v-for="(work, index) in workList" :key="index">
              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">公司名称：</label>
                  <input type="text" class="form-input" placeholder="请输入公司名称" v-model="work.workCompanyName" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">职位名称：</label>
                  <input type="text" class="form-input" placeholder="请输入职位名称" v-model="work.workPositionName" />
                </div>
              </div>

              <div class="form-row">
                <div class="form-item-full">
                  <label class="form-label">入职时间：</label>
                  <input type="date" class="form-input date-picker" v-model="work.workEntryDate" />
                </div>
                <div class="form-item-full">
                  <label class="form-label">离职时间：</label>
                  <input type="date" class="form-input date-picker" v-model="work.workDepartureDate" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">工作描述：</label>
                  <textarea class="form-textarea" placeholder="请描述您的工作内容和职责" v-model="work.workDescription"></textarea>
                </div>
              </div>

              <div class="bottom-buttons">
                <button class="btn btn-cancel" @click="removeWorkExperience(index)" v-if="workList.length > 1 || isEdit">删除</button>
                <button class="btn btn-cancel-section" @click="cancelWorkExperience(index)">取消</button>
                <button class="btn btn-save-section" @click="saveWorkExperience(index)">保存</button>
              </div>
            </div>
          </div>

          <div class="project-section">
            <div class="section-header">
              <div class="section-title">项目经验</div>
              <button class="plus-button" @click="addProjectExperience" title="添加项目经验">+</button>
            </div>
            
            <div class="saved-project-list" v-if="savedProjectList.length > 0">
              <div class="saved-project-card" v-for="(project, index) in savedProjectList" :key="index">
                <div class="card-header">
                  <div class="title-prefix"></div>
                  <div class="card-title">项目经验：</div>
                  <div class="card-time">{{ project.projectStartDate }}-{{ project.projectEndDate }}</div>
                  <div class="card-project">{{ project.projectName }}</div>
                  <div class="card-actions">
                    <button class="action-btn edit-btn" @click="editProject(index)" title="编辑">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M2 12L4 14L14 4L12 2L2 12Z" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                        <path d="M10 6L14 2" stroke="#03a9f4" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                    <button class="action-btn delete-btn" @click="deleteSavedProject(index)" title="删除">
                      <svg width="16" height="16" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg">
                        <path d="M4 4L12 12M12 4L4 12" stroke="#f44336" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </button>
                  </div>
                </div>
                <div class="card-content">
                  <div class="card-label">项目描述：</div>
                  <div class="card-text">{{ project.projectDescription }}</div>
                </div>
                <div class="card-content">
                  <div class="card-label">我的职责：</div>
                  <div class="card-text">{{ project.myResponsibilities }}</div>
                </div>
                <div class="card-content">
                  <div class="card-label">项目成果：</div>
                  <div class="card-text">{{ project.projectAchievements }}</div>
                </div>
              </div>
            </div>
            
            <div class="project-form" v-for="(project, index) in projectList" :key="index">
              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">项目名称：</label>
                  <input type="text" class="form-input" placeholder="请输入项目名称" v-model="project.projectName" />
                </div>
              </div>

              <div class="form-row">
                <div class="form-item-full">
                  <label class="form-label">开始时间：</label>
                  <input type="date" class="form-input date-picker" v-model="project.projectStartDate" />
                </div>
                <div class="form-item-full">
                  <label class="form-label">结束时间：</label>
                  <input type="date" class="form-input date-picker" v-model="project.projectEndDate" />
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">项目描述：</label>
                  <textarea class="form-textarea" placeholder="请描述项目背景、目标和技术栈" v-model="project.projectDescription"></textarea>
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">我的职责：</label>
                  <textarea class="form-textarea" placeholder="请描述您在项目中的具体职责" v-model="project.myResponsibilities"></textarea>
                </div>
              </div>

              <div class="form-row-full">
                <div class="form-item-full">
                  <label class="form-label">项目成果：</label>
                  <textarea class="form-textarea" placeholder="请描述项目的成果和业绩" v-model="project.projectAchievements"></textarea>
                </div>
              </div>

              <div class="bottom-buttons">
                <button class="btn btn-cancel" @click="removeProjectExperience(index)" v-if="projectList.length > 1 || isEdit">删除</button>
                <button class="btn btn-cancel-section" @click="cancelProjectExperience(index)">取消</button>
                <button class="btn btn-save-section" @click="saveProjectExperience(index)">保存</button>
              </div>
            </div>
          </div>

          <div class="other-info-section">
            <div class="form-row-full">
              <div class="form-item-full">
                <label class="form-label">自我评价：</label>
                <textarea class="form-textarea" placeholder="请简要描述您的个人特点、职业素养和优势" v-model="resumeForm.selfEvaluation"></textarea>
              </div>
            </div>

            <div class="form-row-full">
              <div class="form-item-full">
                <label class="form-label">证件照：</label>
                <div class="photo-upload-section">
                  <div class="photo-preview" v-if="resumeForm.photoPath">
                    <img :src="resumeForm.photoPath" alt="证件照" class="preview-image" />
                    <button class="remove-photo-btn" @click="removePhoto">删除</button>
                  </div>
                  <div class="upload-btn-wrapper" v-else>
                    <button class="btn btn-upload">选择照片</button>
                    <input type="file" class="file-input" @change="handlePhotoUpload" accept="image/*" />
                  </div>
                </div>
              </div>
            </div>

            <div class="form-row-full">
              <div class="form-item-full">
                <label class="form-label">附件简历：</label>
                <div v-if="resumeForm.attachmentPath" class="attachment-inline">
                  <a :href="resumeForm.attachmentPath" target="_blank" class="attachment-inline-link">
                    <span class="attachment-icon">📄</span>
                    <span class="attachment-text">{{ getFileName(resumeForm.attachmentPath) }}</span>
                  </a>
                  <button class="btn btn-small" @click="changeAttachment">更换附件</button>
                </div>
                <input v-else type="file" class="form-input" @change="handleFileUpload" accept=".pdf,.doc,.docx" />
              </div>
            </div>
          </div>
        </div>

        <div class="save-section">
          <button class="btn btn-save" @click="saveResume" :disabled="loading">
            {{ loading ? '保存中...' : '保存简历' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import TopNavbar from './TopNavbar.vue'

export default {
  name: 'CreateResume',
  components: {
    TopNavbar
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const activeMenu = ref('my-resume')
    const loading = ref(false)
    const isEdit = ref(false)
    const resumeId = ref(null)
    const editingIndex = ref(null)

    const educationList = ref([{
      schoolName: '',
      majorName: '',
      educationLevel: '',
      enrollmentDate: '',
      graduationDate: '',
      majorCourses: ''
    }])

    const savedEducationList = ref([])

    const workList = ref([{
      workCompanyName: '',
      workPositionName: '',
      workEntryDate: '',
      workDepartureDate: '',
      workDescription: ''
    }])

    const savedWorkList = ref([])

    const projectList = ref([{
      projectName: '',
      projectStartDate: '',
      projectEndDate: '',
      projectDescription: '',
      myResponsibilities: '',
      projectAchievements: ''
    }])

    const savedProjectList = ref([])

    const resumeForm = ref({
      resumeName: '',
      name: '',
      gender: '',
      expectedSalary: '',
      expectedSalaryMin: '',
      expectedSalaryMax: '',
      education: '',
      workExperienceYears: '',
      phone: '',
      email: '',
      photoPath: '',
      skills: '',
      selfEvaluation: '',
      attachmentPath: '',
      isDefault: 0
    })

    const switchMenu = (menuKey) => {
      activeMenu.value = menuKey
      if (menuKey === 'home') {
        router.push('/user')
      } else if (menuKey === 'my-resume') {
        router.push('/my-resume')
      }
    }

    const handleFileUpload = async (event) => {
      const file = event.target.files[0]
      if (!file) return

      const formData = new FormData()
      formData.append('file', file)

      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/upload/file', {
          method: 'POST',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          body: formData
        })

        const data = await response.json()
        if (data.code === 200 && data.data && data.data.url) {
          resumeForm.value.attachmentPath = data.data.url
        } else {
          alert(data.message || '文件上传失败')
        }
      } catch (error) {
        alert('文件上传失败，请重试')
      }
    }

    const changeAttachment = () => {
      resumeForm.value.attachmentPath = ''
    }

    const handlePhotoUpload = async (event) => {
      const file = event.target.files[0]
      if (!file) return

      const formData = new FormData()
      formData.append('file', file)

      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch('/api/upload/image', {
          method: 'POST',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          body: formData
        })

        const data = await response.json()
        if (data.code === 200 && data.data && data.data.url) {
          resumeForm.value.photoPath = data.data.url
        } else {
          alert('照片上传失败')
        }
      } catch (error) {
        alert('照片上传失败，请稍后重试')
      }
    }

    const removePhoto = () => {
      resumeForm.value.photoPath = ''
    }

    const handleSalaryChange = () => {
      const salaryMap = {
        '5k以下': { min: 0, max: 5000 },
        '5k-10k': { min: 5000, max: 10000 },
        '10k-15k': { min: 10000, max: 15000 },
        '15k-20k': { min: 15000, max: 20000 },
        '20k-30k': { min: 20000, max: 30000 },
        '30k以上': { min: 30000, max: 999999 }
      }
      
      const selectedSalary = resumeForm.value.expectedSalary
      if (selectedSalary && salaryMap[selectedSalary]) {
        resumeForm.value.expectedSalaryMin = salaryMap[selectedSalary].min
        resumeForm.value.expectedSalaryMax = salaryMap[selectedSalary].max
      } else {
        resumeForm.value.expectedSalaryMin = ''
        resumeForm.value.expectedSalaryMax = ''
      }
    }

    const getFileName = (path) => {
      if (!path) return ''
      const parts = path.split('/')
      const fileName = parts[parts.length - 1]
      if (fileName.length > 15) {
        return fileName.substring(0, 15) + '...'
      }
      return fileName
    }

    const addEducationExperience = () => {
      const hasIncomplete = educationList.value.some(edu => 
        !edu.schoolName || !edu.majorName || !edu.educationLevel
      )
      if (hasIncomplete) {
        alert('请先完善所有教育经历信息')
        return
      }
      educationList.value.push({
        schoolName: '',
        majorName: '',
        educationLevel: '',
        enrollmentDate: '',
        graduationDate: '',
        majorCourses: ''
      })
    }

    const removeEducationExperience = (index) => {
      educationList.value.splice(index, 1)
    }

    const saveEducationExperience = (index) => {
      const edu = educationList.value[index]
      if (!edu.schoolName || !edu.majorName || !edu.educationLevel) {
        alert('请填写完整的教育经历信息')
        return
      }
      if (isEdit.value) {
        if (editingIndex.value !== null) {
          savedEducationList.value[editingIndex.value] = { ...edu }
          editingIndex.value = null
        } else {
          savedEducationList.value.push({ ...edu })
          educationList.value.splice(index, 1)
          if (educationList.value.length === 0) {
            educationList.value.push({
              schoolName: '',
              majorName: '',
              educationLevel: '',
              enrollmentDate: '',
              graduationDate: '',
              majorCourses: ''
            })
          }
        }
        alert('教育经历保存成功')
      } else {
        savedEducationList.value.push({ ...edu })
        educationList.value.splice(index, 1)
        if (educationList.value.length === 0) {
          educationList.value.push({
            schoolName: '',
            majorName: '',
            educationLevel: '',
            enrollmentDate: '',
            graduationDate: '',
            majorCourses: ''
          })
        }
        alert('教育经历保存成功')
      }
    }

    const editEducation = (index) => {
      const edu = savedEducationList.value[index]
      educationList.value.push({ ...edu })
      savedEducationList.value.splice(index, 1)
      editingIndex.value = index
    }

    const deleteSavedEducation = (index) => {
      if (confirm('确定要删除这条教育经历吗？')) {
        if (isEdit.value) {
          educationList.value.splice(index, 1)
          if (educationList.value.length === 0) {
            educationList.value.push({
              schoolName: '',
              majorName: '',
              educationLevel: '',
              enrollmentDate: '',
              graduationDate: '',
              majorCourses: ''
            })
          }
        } else {
          savedEducationList.value.splice(index, 1)
          if (savedEducationList.value.length === 0) {
            educationList.value.push({
              schoolName: '',
              majorName: '',
              educationLevel: '',
              enrollmentDate: '',
              graduationDate: '',
              majorCourses: ''
            })
          }
        }
      }
    }

    const cancelEducationExperience = (index) => {
      if (confirm('确定要清空当前教育经历吗？')) {
        educationList.value[index] = {
          schoolName: '',
          majorName: '',
          educationLevel: '',
          enrollmentDate: '',
          graduationDate: '',
          majorCourses: ''
        }
      }
    }

    const addWorkExperience = () => {
      const hasIncomplete = workList.value.some(work => 
        !work.workCompanyName || !work.workPositionName
      )
      if (hasIncomplete) {
        alert('请先完善所有工作经历信息')
        return
      }
      workList.value.push({
        workCompanyName: '',
        workPositionName: '',
        workEntryDate: '',
        workDepartureDate: '',
        workDescription: ''
      })
    }

    const removeWorkExperience = (index) => {
      workList.value.splice(index, 1)
    }

    const saveWorkExperience = (index) => {
      const work = workList.value[index]
      if (!work.workCompanyName || !work.workPositionName) {
        alert('请填写完整的工作经历信息')
        return
      }
      if (isEdit.value) {
        if (editingIndex.value !== null) {
          savedWorkList.value[editingIndex.value] = { ...work }
          editingIndex.value = null
        } else {
          savedWorkList.value.push({ ...work })
          workList.value.splice(index, 1)
          if (workList.value.length === 0) {
            workList.value.push({
              workCompanyName: '',
              workPositionName: '',
              workEntryDate: '',
              workDepartureDate: '',
              workDescription: ''
            })
          }
        }
        alert('工作经历保存成功')
      } else {
        savedWorkList.value.push({ ...work })
        workList.value.splice(index, 1)
        if (workList.value.length === 0) {
          workList.value.push({
            workCompanyName: '',
            workPositionName: '',
            workEntryDate: '',
            workDepartureDate: '',
            workDescription: ''
          })
        }
        alert('工作经历保存成功')
      }
    }

    const editWork = (index) => {
      const work = savedWorkList.value[index]
      workList.value.push({ ...work })
      savedWorkList.value.splice(index, 1)
      editingIndex.value = index
    }

    const deleteSavedWork = (index) => {
      if (confirm('确定要删除这条工作经历吗？')) {
        if (isEdit.value) {
          workList.value.splice(index, 1)
          if (workList.value.length === 0) {
            workList.value.push({
              workCompanyName: '',
              workPositionName: '',
              workEntryDate: '',
              workDepartureDate: '',
              workDescription: ''
            })
          }
        } else {
          savedWorkList.value.splice(index, 1)
          if (savedWorkList.value.length === 0) {
            workList.value.push({
              workCompanyName: '',
              workPositionName: '',
              workEntryDate: '',
              workDepartureDate: '',
              workDescription: ''
            })
          }
        }
      }
    }

    const cancelWorkExperience = (index) => {
      if (confirm('确定要清空当前工作经历吗？')) {
        workList.value[index] = {
          workCompanyName: '',
          workPositionName: '',
          workEntryDate: '',
          workDepartureDate: '',
          workDescription: ''
        }
      }
    }

    const addProjectExperience = () => {
      const hasIncomplete = projectList.value.some(project => 
        !project.projectName
      )
      if (hasIncomplete) {
        alert('请先完善所有项目经验信息')
        return
      }
      projectList.value.push({
        projectName: '',
        projectStartDate: '',
        projectEndDate: '',
        projectDescription: '',
        myResponsibilities: '',
        projectAchievements: ''
      })
    }

    const removeProjectExperience = (index) => {
      projectList.value.splice(index, 1)
    }

    const saveProjectExperience = (index) => {
      const project = projectList.value[index]
      if (!project.projectName) {
        alert('请填写完整的项目经验信息')
        return
      }
      if (isEdit.value) {
        if (editingIndex.value !== null) {
          savedProjectList.value[editingIndex.value] = { ...project }
          editingIndex.value = null
        } else {
          savedProjectList.value.push({ ...project })
          projectList.value.splice(index, 1)
          if (projectList.value.length === 0) {
            projectList.value.push({
              projectName: '',
              projectStartDate: '',
              projectEndDate: '',
              projectDescription: '',
              myResponsibilities: '',
              projectAchievements: ''
            })
          }
        }
        alert('项目经验保存成功')
      } else {
        savedProjectList.value.push({ ...project })
        projectList.value.splice(index, 1)
        if (projectList.value.length === 0) {
          projectList.value.push({
            projectName: '',
            projectStartDate: '',
            projectEndDate: '',
            projectDescription: '',
            myResponsibilities: '',
            projectAchievements: ''
          })
        }
        alert('项目经验保存成功')
      }
    }

    const editProject = (index) => {
      const project = savedProjectList.value[index]
      projectList.value.push({ ...project })
      savedProjectList.value.splice(index, 1)
      editingIndex.value = index
    }

    const deleteSavedProject = (index) => {
      if (confirm('确定要删除这条项目经验吗？')) {
        if (isEdit.value) {
          projectList.value.splice(index, 1)
          if (projectList.value.length === 0) {
            projectList.value.push({
              projectName: '',
              projectStartDate: '',
              projectEndDate: '',
              projectDescription: '',
              myResponsibilities: '',
              projectAchievements: ''
            })
          }
        } else {
          savedProjectList.value.splice(index, 1)
          if (savedProjectList.value.length === 0) {
            projectList.value.push({
              projectName: '',
              projectStartDate: '',
              projectEndDate: '',
              projectDescription: '',
              myResponsibilities: '',
              projectAchievements: ''
            })
          }
        }
      }
    }

    const cancelProjectExperience = (index) => {
      if (confirm('确定要清空当前项目经验吗？')) {
        projectList.value[index] = {
          projectName: '',
          projectStartDate: '',
          projectEndDate: '',
          projectDescription: '',
          myResponsibilities: '',
          projectAchievements: ''
        }
      }
    }

    const loadResumeDetail = async () => {
      const id = route.params.id
      if (!id) return

      isEdit.value = true
      resumeId.value = id

      try {
        const token = localStorage.getItem('user_token')
        const response = await fetch(`/api/resume/${id}`, {
          method: 'GET',
          headers: {
            'X-Access-Token': `Bearer ${token}`
          },
          credentials: 'include'
        })
        const data = await response.json()
        
        if (data.code === 200 && data.data) {
          const resume = data.data
          resumeForm.value = {
            resumeName: resume.resumeName || '',
            name: resume.name || '',
            gender: resume.gender || '',
            expectedSalary: resume.expectedSalary || '',
            expectedSalaryMin: resume.expectedSalaryMin || '',
            expectedSalaryMax: resume.expectedSalaryMax || '',
            education: resume.education || '',
            workExperienceYears: resume.workExperienceYears || '',
            phone: resume.phone || '',
            email: resume.email || '',
            photoPath: resume.photoPath || '',
            skills: resume.skills || '',
            selfEvaluation: resume.selfEvaluation || '',
            attachmentPath: resume.attachmentPath || '',
            schoolName: resume.schoolName || '',
            majorName: resume.majorName || '',
            educationLevel: resume.educationLevel || '',
            enrollmentDate: resume.enrollmentDate || '',
            graduationDate: resume.graduationDate || '',
            majorCourses: resume.majorCourses || '',
            workCompanyName: resume.workCompanyName || '',
            workPositionName: resume.workPositionName || '',
            workEntryDate: resume.workEntryDate || '',
            workDepartureDate: resume.workDepartureDate || '',
            workDescription: resume.workDescription || '',
            projectName: resume.projectName || '',
            projectStartDate: resume.projectStartDate || '',
            projectEndDate: resume.projectEndDate || '',
            projectDescription: resume.projectDescription || '',
            myResponsibilities: resume.myResponsibilities || '',
            projectAchievements: resume.projectAchievements || '',
            isDefault: resume.isDefault || 0
          }

          if (resume.educationExperience && resume.educationExperience.trim() !== '') {
            try {
              const parsedEducation = JSON.parse(resume.educationExperience)
              if (parsedEducation.length > 0) {
                educationList.value = parsedEducation.map(edu => ({
                  schoolName: edu.schoolName || '',
                  majorName: edu.majorName || '',
                  educationLevel: edu.educationLevel || '',
                  enrollmentDate: edu.enrollmentDate || '',
                  graduationDate: edu.graduationDate || '',
                  majorCourses: edu.majorCourses || ''
                }))
              } else {
                educationList.value = [{
                  schoolName: '',
                  majorName: '',
                  educationLevel: '',
                  enrollmentDate: '',
                  graduationDate: '',
                  majorCourses: ''
                }]
              }
              savedEducationList.value = []
            } catch (e) {
              if (resume.schoolName || resume.majorName || resume.educationLevel) {
                educationList.value = [{
                  schoolName: resume.schoolName || '',
                  majorName: resume.majorName || '',
                  educationLevel: resume.educationLevel || '',
                  enrollmentDate: resume.enrollmentDate || '',
                  graduationDate: resume.graduationDate || '',
                  majorCourses: resume.majorCourses || ''
                }]
                savedEducationList.value = []
              }
            }
          } else if (resume.schoolName || resume.majorName || resume.educationLevel) {
            educationList.value = [{
              schoolName: resume.schoolName || '',
              majorName: resume.majorName || '',
              educationLevel: resume.educationLevel || '',
              enrollmentDate: resume.enrollmentDate || '',
              graduationDate: resume.graduationDate || '',
              majorCourses: resume.majorCourses || ''
            }]
            savedEducationList.value = []
          } else {
            educationList.value = [{
              schoolName: '',
              majorName: '',
              educationLevel: '',
              enrollmentDate: '',
              graduationDate: '',
              majorCourses: ''
            }]
            savedEducationList.value = []
          }

          if (resume.workExperience) {
            try {
              const parsedWorks = JSON.parse(resume.workExperience)
              if (parsedWorks.length > 0) {
                workList.value = parsedWorks.map(work => ({
                  workCompanyName: work.workCompanyName || '',
                  workPositionName: work.workPositionName || '',
                  workEntryDate: work.workEntryDate || '',
                  workDepartureDate: work.workDepartureDate || '',
                  workDescription: work.workDescription || ''
                }))
              } else {
                workList.value = [{
                  workCompanyName: '',
                  workPositionName: '',
                  workEntryDate: '',
                  workDepartureDate: '',
                  workDescription: ''
                }]
              }
              savedWorkList.value = []
            } catch (e) {
              workList.value = [{
                workCompanyName: resume.workCompanyName || '',
                workPositionName: resume.workPositionName || '',
                workEntryDate: resume.workEntryDate || '',
                workDepartureDate: resume.workDepartureDate || '',
                workDescription: resume.workDescription || ''
              }]
              savedWorkList.value = []
            }
          } else {
            workList.value = [{
              workCompanyName: '',
              workPositionName: '',
              workEntryDate: '',
              workDepartureDate: '',
              workDescription: ''
            }]
            savedWorkList.value = []
          }

          if (resume.projectExperience) {
            try {
              const parsedProjects = JSON.parse(resume.projectExperience)
              if (parsedProjects.length > 0) {
                projectList.value = parsedProjects.map(project => ({
                  projectName: project.projectName || '',
                  projectStartDate: project.projectStartDate || '',
                  projectEndDate: project.projectEndDate || '',
                  projectDescription: project.projectDescription || '',
                  myResponsibilities: project.myResponsibilities || '',
                  projectAchievements: project.projectAchievements || ''
                }))
              } else {
                projectList.value = [{
                  projectName: '',
                  projectStartDate: '',
                  projectEndDate: '',
                  projectDescription: '',
                  myResponsibilities: '',
                  projectAchievements: ''
                }]
              }
              savedProjectList.value = []
            } catch (e) {
              projectList.value = [{
                projectName: resume.projectName || '',
                projectStartDate: resume.projectStartDate || '',
                projectEndDate: resume.projectEndDate || '',
                projectDescription: resume.projectDescription || '',
                myResponsibilities: resume.myResponsibilities || '',
                projectAchievements: resume.projectAchievements || ''
              }]
              savedProjectList.value = []
            }
          } else {
            projectList.value = [{
              projectName: '',
              projectStartDate: '',
              projectEndDate: '',
              projectDescription: '',
              myResponsibilities: '',
              projectAchievements: ''
            }]
            savedProjectList.value = []
          }
        } else {
          alert('获取简历详情失败')
          router.push('/my-resume')
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
        router.push('/my-resume')
      }
    }

    const saveResume = async () => {
      if (!resumeForm.value.resumeName || !resumeForm.value.resumeName.trim()) {
        alert('请输入简历名称')
        return
      }

      loading.value = true

      try {
        const token = localStorage.getItem('user_token')
        if (!token) {
          alert('请先登录')
          router.push('/login')
          return
        }

        let finalEducationList = []
        let finalWorkList = []
        let finalProjectList = []

        if (isEdit.value) {
          finalEducationList = [...savedEducationList.value, ...educationList.value.filter(edu => edu.schoolName && edu.majorName && edu.educationLevel)]
          finalWorkList = [...savedWorkList.value, ...workList.value.filter(work => work.workCompanyName && work.workPositionName)]
          finalProjectList = [...savedProjectList.value, ...projectList.value.filter(project => project.projectName)]
        } else {
          finalEducationList = [...savedEducationList.value, ...educationList.value.filter(edu => edu.schoolName && edu.majorName && edu.educationLevel)]
          finalWorkList = [...savedWorkList.value, ...workList.value.filter(work => work.workCompanyName && work.workPositionName)]
          finalProjectList = [...savedProjectList.value, ...projectList.value.filter(project => project.projectName)]
        }

        const payload = {
          ...resumeForm.value,
          educationExperience: JSON.stringify(finalEducationList),
          workExperience: JSON.stringify(finalWorkList),
          projectExperience: JSON.stringify(finalProjectList)
        }

        if (finalEducationList.length > 0) {
          const firstEdu = finalEducationList[0]
          payload.schoolName = firstEdu.schoolName
          payload.majorName = firstEdu.majorName
          payload.educationLevel = firstEdu.educationLevel
          payload.enrollmentDate = firstEdu.enrollmentDate
          payload.graduationDate = firstEdu.graduationDate
          payload.majorCourses = firstEdu.majorCourses
          payload.education = firstEdu.educationLevel
          payload.major = firstEdu.majorName
        }

        if (finalWorkList.length > 0) {
          const firstWork = finalWorkList[0]
          payload.workCompanyName = firstWork.workCompanyName
          payload.workPositionName = firstWork.workPositionName
          payload.workEntryDate = firstWork.workEntryDate
          payload.workDepartureDate = firstWork.workDepartureDate
          payload.workDescription = firstWork.workDescription
        }

        if (finalProjectList.length > 0) {
          const firstProject = finalProjectList[0]
          payload.projectName = firstProject.projectName
          payload.projectStartDate = firstProject.projectStartDate
          payload.projectEndDate = firstProject.projectEndDate
          payload.projectDescription = firstProject.projectDescription
          payload.myResponsibilities = firstProject.myResponsibilities
          payload.projectAchievements = firstProject.projectAchievements
        }

        if (isEdit.value) {
          payload.id = resumeId.value
        }

        const url = isEdit.value ? '/api/resume/update' : '/api/resume/create'
        const method = isEdit.value ? 'PUT' : 'POST'

        const response = await fetch(url, {
          method: method,
          headers: {
            'Content-Type': 'application/json',
            'X-Access-Token': `Bearer ${token}`
          },
          body: JSON.stringify(payload)
        })

        const data = await response.json()

        if (response.ok && data.code === 200) {
          alert(isEdit.value ? '简历更新成功' : '简历创建成功')
          router.push('/my-resume')
        } else {
          alert(`${isEdit.value ? '更新' : '创建'}简历失败：${data.message || '未知错误'}`)
        }
      } catch (error) {
        alert('网络错误，请稍后重试')
      } finally {
        loading.value = false
      }
    }

    onMounted(() => {
      loadResumeDetail()
    })

    return {
      activeMenu,
      switchMenu,
      resumeForm,
      saveResume,
      handleFileUpload,
      handlePhotoUpload,
      removePhoto,
      changeAttachment,
      handleSalaryChange,
      getFileName,
      loading,
      isEdit,
      editingIndex,
      educationList,
      workList,
      projectList,
      savedEducationList,
      savedWorkList,
      savedProjectList,
      addEducationExperience,
      removeEducationExperience,
      saveEducationExperience,
      cancelEducationExperience,
      editEducation,
      deleteSavedEducation,
      addWorkExperience,
      removeWorkExperience,
      saveWorkExperience,
      cancelWorkExperience,
      editWork,
      deleteSavedWork,
      addProjectExperience,
      removeProjectExperience,
      saveProjectExperience,
      cancelProjectExperience,
      editProject,
      deleteSavedProject
    }
  }
}
</script>

<style scoped>
.create-resume-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.resume-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.resume-header {
  background: white;
  padding: 30px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.resume-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.resume-content {
  min-height: 400px;
  background: white;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-title {
  text-align: center;
  font-size: 32px;
  font-weight: bold;
  color: #000;
  margin-bottom: 40px;
}

.form-section {
  margin-bottom: 30px;
  padding: 30px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  margin-bottom: 20px;
}

.form-item {
  display: flex;
  flex-direction: row;
  align-items: center;
  gap: 8px;
}

.form-label {
  font-size: 14px;
  color: #000;
  font-weight: 500;
  min-width: 80px;
  flex-shrink: 0;
}

.label-right-align {
  text-align: right;
}

.form-input,
.form-select {
  flex: 1;
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  color: #333;
  outline: none;
  transition: all 0.3s;
  background-color: white;
  box-sizing: border-box;
}

.form-input::placeholder {
  color: #999;
}

.form-input:focus,
.form-select:focus {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.education-section {
  margin-bottom: 30px;
  padding: 30px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.saved-education-list {
  margin-bottom: 20px;
}

.saved-education-card {
  background-color: #f8f9fa;
  border-radius: 4px;
  padding: 20px 25px;
  margin-bottom: 12px;
  border: 1px solid #e0e0e0;
}

.saved-work-list {
  margin-bottom: 15px;
}

.saved-work-card {
  background-color: #f8f9fa;
  border-radius: 4px;
  padding: 20px 25px;
  margin-bottom: 12px;
  border: 1px solid #e0e0e0;
}

.saved-project-list {
  margin-bottom: 15px;
}

.saved-project-card {
  background-color: #f8f9fa;
  border-radius: 4px;
  padding: 20px 25px;
  margin-bottom: 12px;
  border: 1px solid #e0e0e0;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.title-prefix {
  width: 8px;
  height: 18px;
  background-color: #00c853;
  border-radius: 2px;
  flex-shrink: 0;
}

.card-title {
  font-size: 16px;
  font-weight: bold;
  color: #000000;
  flex-shrink: 0;
}

.card-time {
  font-size: 16px;
  color: #000000;
  flex-shrink: 0;
}

.card-school {
  font-size: 16px;
  color: #00bcd4;
  flex: 1;
}

.card-company {
  font-size: 16px;
  color: #00bcd4;
  flex: 1;
}

.card-project {
  font-size: 16px;
  color: #00bcd4;
  flex: 1;
}

.card-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.action-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.2s;
}

.action-btn:hover {
  opacity: 0.7;
}

.card-content {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-left: 18px;
}

.card-label {
  font-size: 16px;
  color: #000000;
  flex-shrink: 0;
}

.card-text {
  font-size: 16px;
  color: #000000;
  flex: 1;
}

.work-section {
  margin-bottom: 30px;
  padding: 30px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.project-section {
  margin-bottom: 30px;
  padding: 30px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.other-info-section {
  margin-bottom: 30px;
  padding: 30px;
  background-color: #fafafa;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  color: #000;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #1890ff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #1890ff;
}

.section-header .section-title {
  margin-bottom: 0;
  border-bottom: none;
  padding-bottom: 0;
}

.plus-button {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background-color: #1890ff;
  color: white;
  border: none;
  font-size: 22px;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  line-height: 1;
  padding: 0;
}

.plus-button:hover {
  background-color: #40a9ff;
  transform: scale(1.1);
}

.plus-button:active {
  transform: scale(0.95);
}

.education-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-row-full {
  width: 100%;
}

.form-item-full {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.date-picker {
  cursor: pointer;
  color: #333;
  background-color: white;
}

.date-picker::-webkit-calendar-picker-indicator {
  cursor: pointer;
  opacity: 0.6;
  filter: invert(0.5);
}

.date-picker::-webkit-calendar-picker-indicator:hover {
  opacity: 1;
  filter: invert(0.3);
}

.date-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.calendar-icon {
  position: absolute;
  left: 12px;
  font-size: 16px;
  z-index: 1;
}

.date-input-wrapper .date-input {
  padding-left: 40px;
}

.form-textarea {
  width: 100%;
  min-height: 120px;
  padding: 12px 15px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  color: #333;
  outline: none;
  transition: all 0.3s;
  resize: vertical;
  background-color: white;
}

.form-textarea::placeholder {
  color: #999;
}

.form-textarea:focus {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

.attachment-inline {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 5px;
}

.attachment-inline-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: white;
  text-decoration: none;
  border-radius: 4px;
  transition: all 0.3s;
  cursor: pointer;
  font-size: 12px;
  max-width: 200px;
}

.attachment-inline-link .attachment-icon {
  font-size: 14px;
  flex-shrink: 0;
}

.attachment-inline-link .attachment-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.attachment-inline-link:hover {
  background: linear-gradient(135deg, #40a9ff 0%, #1890ff 100%);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.3);
}

.attachment-inline .btn-small {
  padding: 6px 12px;
  font-size: 12px;
  height: 30px;
}

.photo-upload-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.photo-preview {
  position: relative;
  width: 150px;
  height: 200px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  overflow: hidden;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-photo-btn {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: rgba(0, 0, 0, 0.7);
  color: white;
  border: none;
  padding: 8px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}

.remove-photo-btn:hover {
  background-color: rgba(0, 0, 0, 0.9);
}

.upload-btn-wrapper {
  position: relative;
  overflow: hidden;
  display: inline-block;
}

.btn-upload {
  border: 1px solid #d9d9d9;
  color: #666;
  background-color: white;
  padding: 10px 20px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-upload:hover {
  border-color: #1890ff;
  color: #1890ff;
}

.file-input {
  position: absolute;
  left: 0;
  top: 0;
  opacity: 0;
  width: 100%;
  height: 100%;
  cursor: pointer;
}

.bottom-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.btn-cancel {
  background-color: white;
  color: #666;
  border: 1px solid #d9d9d9;
  padding: 10px 30px;
}

.btn-cancel:hover {
  border-color: #999;
  color: #333;
}

.btn-save-section {
  background-color: #1890ff;
  color: white;
  padding: 10px 30px;
}

.btn-save-section:hover {
  background-color: #40a9ff;
}

.btn-cancel-section {
  background-color: #ff4d4f;
  color: white;
  padding: 10px 30px;
}

.btn-cancel-section:hover {
  background-color: #ff7875;
}

.form-select {
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23999' d='M6 9L1 4h10z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 15px center;
  padding-right: 40px;
}

.form-select option {
  color: #333;
}

.function-buttons {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 30px;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-green {
  background-color: #52c41a;
  color: white;
  padding: 12px 24px;
  font-size: 15px;
  align-self: flex-start;
}

.btn-green:hover {
  background-color: #73d13d;
}

.save-section {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.btn-save {
  background-color: #1890ff;
  color: white;
  padding: 12px 40px;
  font-size: 16px;
  font-weight: 500;
}

.btn-save:hover {
  background-color: #40a9ff;
}
</style>
