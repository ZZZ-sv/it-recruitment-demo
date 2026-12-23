<template>
  <view class="edit-resume-container">
    <announcement-bar />
    
    <view class="form-section">
      <view class="form-row">
        <view class="form-item">
          <text class="form-label">简历名称：</text>
          <input class="form-input" placeholder="请输入简历名称" v-model="resumeForm.resumeName" />
        </view>
        <view class="form-item">
          <text class="form-label">姓名：</text>
          <input class="form-input" placeholder="请输入姓名" v-model="resumeForm.name" />
        </view>
      </view>

      <view class="form-row">
        <view class="form-item">
          <text class="form-label">期望薪资：</text>
          <picker class="form-picker" :value="salaryIndex" :range="salaryOptions" @change="handleSalaryChange">
            <view class="picker-text">{{ resumeForm.expectedSalary || '请选择期望薪资' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">性别：</text>
          <picker class="form-picker" :value="genderIndex" :range="genderOptions" @change="handleGenderChange">
            <view class="picker-text">{{ resumeForm.gender || '请选择性别' }}</view>
          </picker>
        </view>
      </view>

      <view class="form-row">
        <view class="form-item">
          <text class="form-label">工作经验：</text>
          <picker class="form-picker" :value="experienceIndex" :range="experienceOptions" @change="handleExperienceChange">
            <view class="picker-text">{{ resumeForm.workExperienceYears || '请选择工作经验' }}</view>
          </picker>
        </view>
        <view class="form-item">
          <text class="form-label">学历：</text>
          <picker class="form-picker" :value="educationIndex" :range="educationOptions" @change="handleEducationChange">
            <view class="picker-text">{{ resumeForm.education || '请选择学历' }}</view>
          </picker>
        </view>
      </view>

      <view class="form-row">
        <view class="form-item">
          <text class="form-label">联系电话：</text>
          <input class="form-input" placeholder="请输入联系电话" v-model="resumeForm.phone" />
        </view>
        <view class="form-item">
          <text class="form-label">邮箱：</text>
          <input class="form-input" placeholder="请输入联系邮箱" v-model="resumeForm.email" />
        </view>
      </view>

      <view class="form-row-full">
        <view class="form-item-full">
          <text class="form-label">技能（用逗号分隔）：</text>
          <textarea class="form-textarea" placeholder="例如：Java, Python, MySQL, Vue.js" v-model="resumeForm.skills"></textarea>
        </view>
      </view>
    </view>

    <view class="function-buttons">
      <view class="education-section">
        <view class="section-header">
          <text class="section-title">教育经历</text>
          <view class="plus-button" @click="addEducationExperience">+</view>
        </view>

        <view class="saved-education-list" v-if="savedEducationList.length > 0">
          <view class="saved-education-card" v-for="(edu, index) in savedEducationList" :key="index">
            <view class="card-header">
              <view class="title-prefix"></view>
              <text class="card-title">教育经历：</text>
              <text class="card-time">{{ edu.enrollmentDate }}-{{ edu.graduationDate }}</text>
              <text class="card-school">{{ edu.schoolName }} {{ edu.majorName }}（{{ edu.educationLevel }}）</text>
              <view class="card-actions">
                <text class="action-btn edit-btn" @click="editEducation(index)">编辑</text>
                <text class="action-btn delete-btn" @click="deleteSavedEducation(index)">删除</text>
              </view>
            </view>
            <view class="card-content">
              <text class="card-label">主修课程：</text>
              <text class="card-text">{{ edu.majorCourses }}</text>
            </view>
          </view>
        </view>

        <view class="education-form" v-for="(edu, index) in educationList" :key="index">
          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">学校名称：</text>
              <input class="form-input" placeholder="请输入学校名称" v-model="edu.schoolName" />
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">专业名称：</text>
              <input class="form-input" placeholder="请输入专业名称" v-model="edu.majorName" />
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">选择学历：</text>
              <picker class="form-picker" :value="edu.educationIndex" :range="educationOptions" @change="(e) => handleEducationLevelChange(e, index)">
                <view class="picker-text">{{ edu.educationLevel || '请选择学历' }}</view>
              </picker>
            </view>
          </view>

          <view class="form-row">
            <view class="form-item-full">
              <text class="form-label">入学时间：</text>
              <picker class="form-picker" mode="date" :value="edu.enrollmentDate" @change="(e) => handleEnrollmentDateChange(e, index)">
                <view class="picker-text">{{ edu.enrollmentDate || '请选择入学时间' }}</view>
              </picker>
            </view>
            <view class="form-item-full">
              <text class="form-label">毕业时间：</text>
              <picker class="form-picker" mode="date" :value="edu.graduationDate" @change="(e) => handleGraduationDateChange(e, index)">
                <view class="picker-text">{{ edu.graduationDate || '请选择毕业时间' }}</view>
              </picker>
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">主修课程：</text>
              <textarea class="form-textarea" placeholder="请填写主修课程" v-model="edu.majorCourses"></textarea>
            </view>
          </view>

          <view class="bottom-buttons">
            <text class="btn btn-cancel" @click="removeEducationExperience(index)" v-if="educationList.length > 1">删除</text>
            <text class="btn btn-cancel-section" @click="cancelEducationExperience(index)">取消</text>
            <text class="btn btn-save-section" @click="saveEducationExperience(index)">保存</text>
          </view>
        </view>
      </view>

      <view class="work-section">
        <view class="section-header">
          <text class="section-title">工作经历</text>
          <view class="plus-button" @click="addWorkExperience">+</view>
        </view>

        <view class="saved-work-list" v-if="savedWorkList.length > 0">
          <view class="saved-work-card" v-for="(work, index) in savedWorkList" :key="index">
            <view class="card-header">
              <view class="title-prefix"></view>
              <text class="card-title">工作经历：</text>
              <text class="card-time">{{ work.workEntryDate }}-{{ work.workDepartureDate }}</text>
              <text class="card-company">{{ work.workCompanyName }} {{ work.workPositionName }}</text>
              <view class="card-actions">
                <text class="action-btn edit-btn" @click="editWork(index)">编辑</text>
                <text class="action-btn delete-btn" @click="deleteSavedWork(index)">删除</text>
              </view>
            </view>
            <view class="card-content">
              <text class="card-label">工作描述：</text>
              <text class="card-text">{{ work.workDescription }}</text>
            </view>
          </view>
        </view>

        <view class="work-form" v-for="(work, index) in workList" :key="index">
          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">公司名称：</text>
              <input class="form-input" placeholder="请输入公司名称" v-model="work.workCompanyName" />
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">职位名称：</text>
              <input class="form-input" placeholder="请输入职位名称" v-model="work.workPositionName" />
            </view>
          </view>

          <view class="form-row">
            <view class="form-item-full">
              <text class="form-label">入职时间：</text>
              <picker class="form-picker" mode="date" :value="work.workEntryDate" @change="(e) => handleWorkEntryDateChange(e, index)">
                <view class="picker-text">{{ work.workEntryDate || '请选择入职时间' }}</view>
              </picker>
            </view>
            <view class="form-item-full">
              <text class="form-label">离职时间：</text>
              <picker class="form-picker" mode="date" :value="work.workDepartureDate" @change="(e) => handleWorkDepartureDateChange(e, index)">
                <view class="picker-text">{{ work.workDepartureDate || '请选择离职时间' }}</view>
              </picker>
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">工作描述：</text>
              <textarea class="form-textarea" placeholder="请描述您的工作内容和职责" v-model="work.workDescription"></textarea>
            </view>
          </view>

          <view class="bottom-buttons">
            <text class="btn btn-cancel" @click="removeWorkExperience(index)" v-if="workList.length > 1">删除</text>
            <text class="btn btn-cancel-section" @click="cancelWorkExperience(index)">取消</text>
            <text class="btn btn-save-section" @click="saveWorkExperience(index)">保存</text>
          </view>
        </view>
      </view>

      <view class="project-section">
        <view class="section-header">
          <text class="section-title">项目经验</text>
          <view class="plus-button" @click="addProjectExperience">+</view>
        </view>

        <view class="saved-project-list" v-if="savedProjectList.length > 0">
          <view class="saved-project-card" v-for="(project, index) in savedProjectList" :key="index">
            <view class="card-header">
              <view class="title-prefix"></view>
              <text class="card-title">项目经验：</text>
              <text class="card-time">{{ project.projectStartDate }}-{{ project.projectEndDate }}</text>
              <text class="card-project">{{ project.projectName }}</text>
              <view class="card-actions">
                <text class="action-btn edit-btn" @click="editProject(index)">编辑</text>
                <text class="action-btn delete-btn" @click="deleteSavedProject(index)">删除</text>
              </view>
            </view>
            <view class="card-content">
              <text class="card-label">项目描述：</text>
              <text class="card-text">{{ project.projectDescription }}</text>
            </view>
            <view class="card-content">
              <text class="card-label">我的职责：</text>
              <text class="card-text">{{ project.myResponsibilities }}</text>
            </view>
            <view class="card-content">
              <text class="card-label">项目成果：</text>
              <text class="card-text">{{ project.projectAchievements }}</text>
            </view>
          </view>
        </view>

        <view class="project-form" v-for="(project, index) in projectList" :key="index">
          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">项目名称：</text>
              <input class="form-input" placeholder="请输入项目名称" v-model="project.projectName" />
            </view>
          </view>

          <view class="form-row">
            <view class="form-item-full">
              <text class="form-label">开始时间：</text>
              <picker class="form-picker" mode="date" :value="project.projectStartDate" @change="(e) => handleProjectStartDateChange(e, index)">
                <view class="picker-text">{{ project.projectStartDate || '请选择开始时间' }}</view>
              </picker>
            </view>
            <view class="form-item-full">
              <text class="form-label">结束时间：</text>
              <picker class="form-picker" mode="date" :value="project.projectEndDate" @change="(e) => handleProjectEndDateChange(e, index)">
                <view class="picker-text">{{ project.projectEndDate || '请选择结束时间' }}</view>
              </picker>
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">项目描述：</text>
              <textarea class="form-textarea" placeholder="请描述项目背景、目标和技术栈" v-model="project.projectDescription"></textarea>
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">我的职责：</text>
              <textarea class="form-textarea" placeholder="请描述您在项目中的具体职责" v-model="project.myResponsibilities"></textarea>
            </view>
          </view>

          <view class="form-row-full">
            <view class="form-item-full">
              <text class="form-label">项目成果：</text>
              <textarea class="form-textarea" placeholder="请描述项目的成果和业绩" v-model="project.projectAchievements"></textarea>
            </view>
          </view>

          <view class="bottom-buttons">
            <text class="btn btn-cancel" @click="removeProjectExperience(index)" v-if="projectList.length > 1">删除</text>
            <text class="btn btn-cancel-section" @click="cancelProjectExperience(index)">取消</text>
            <text class="btn btn-save-section" @click="saveProjectExperience(index)">保存</text>
          </view>
        </view>
      </view>

      <view class="other-info-section">
        <view class="form-row-full">
          <view class="form-item-full">
            <text class="form-label">自我评价：</text>
            <textarea class="form-textarea" placeholder="请简要描述您的个人特点、职业素养和优势" v-model="resumeForm.selfEvaluation"></textarea>
          </view>
        </view>

        <view class="form-row-full">
          <view class="form-item-full">
            <text class="form-label">证件照：</text>
            <view class="photo-upload-section">
              <view class="photo-preview" v-if="resumeForm.photoPath">
                <image :src="resumeForm.photoPath" class="preview-image" mode="aspectFill" />
                <text class="remove-photo-btn" @click="removePhoto">删除</text>
              </view>
              <view class="upload-btn-wrapper" v-else>
                <text class="btn btn-upload" @click="handlePhotoUpload">选择照片</text>
              </view>
            </view>
          </view>
        </view>

        <view class="form-row-full">
          <view class="form-item-full">
            <text class="form-label">附件简历：</text>
            <view v-if="resumeForm.attachmentPath" class="attachment-inline">
              <text class="attachment-text">{{ getFileName(resumeForm.attachmentPath) }}</text>
              <text class="btn btn-small" @click="changeAttachment">更换附件</text>
            </view>
            <text class="btn btn-upload" v-else @click="handleFileUpload">选择文件</text>
          </view>
        </view>
      </view>
    </view>

    <view class="save-section">
      <view class="save-button" @click="updateResume" :class="{ disabled: loading }">
        <text class="save-text">{{ loading ? '保存中...' : '保存简历' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import AnnouncementBar from '../../components/announcement-bar/announcement-bar.vue'

const loading = ref(false)
const resumeId = ref(null)

const resumeForm = ref({
  id: null,
  resumeName: '',
  name: '',
  gender: '',
  expectedSalary: '',
  expectedSalaryMin: '',
  expectedSalaryMax: '',
  workExperienceYears: '',
  education: '',
  phone: '',
  email: '',
  skills: '',
  selfEvaluation: '',
  photoPath: '',
  attachmentPath: '',
  isDefault: 0
})

const salaryOptions = ['5k以下', '5k-10k', '10k-15k', '15k-20k', '20k-30k', '30k以上']
const genderOptions = ['男', '女']
const experienceOptions = ['应届生', '1年以下', '1-3年', '3-5年', '5-10年', '10年以上']
const educationOptions = ['高中及以下', '大专', '本科', '硕士', '博士']

const salaryIndex = ref(-1)
const genderIndex = ref(-1)
const experienceIndex = ref(-1)
const educationIndex = ref(-1)

const educationList = ref([])
const savedEducationList = ref([])
const workList = ref([])
const savedWorkList = ref([])
const projectList = ref([])
const savedProjectList = ref([])

const fetchResumeDetail = async () => {
  try {
    loading.value = true
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      uni.navigateBack()
      return
    }

    const response = await uni.request({
      url: `http://localhost:8080/api/resume/${resumeId.value}`,
      method: 'GET',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      }
    })

    const data = response.data
    if (data.code === 200 && data.data) {
      const resume = data.data
      
      savedEducationList.value = []
      savedWorkList.value = []
      savedProjectList.value = []
      educationList.value = []
      workList.value = []
      projectList.value = []
      
      if (resume.educationExperience && resume.educationExperience.trim() !== '') {
        try {
          const parsedEducation = JSON.parse(resume.educationExperience)
          if (parsedEducation.length > 0) {
            educationList.value = parsedEducation.map(edu => ({
              schoolName: edu.schoolName || '',
              majorName: edu.majorName || '',
              educationLevel: edu.educationLevel || '',
              educationIndex: educationOptions.indexOf(edu.educationLevel) || -1,
              enrollmentDate: edu.enrollmentDate || '',
              graduationDate: edu.graduationDate || '',
              majorCourses: edu.majorCourses || ''
            }))
          } else {
            educationList.value = [{
              schoolName: '',
              majorName: '',
              educationLevel: '',
              educationIndex: -1,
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
              educationIndex: educationOptions.indexOf(resume.educationLevel) || -1,
              enrollmentDate: resume.enrollmentDate || '',
              graduationDate: resume.graduationDate || '',
              majorCourses: resume.majorCourses || ''
            }]
          } else {
            educationList.value = [{
              schoolName: '',
              majorName: '',
              educationLevel: '',
              educationIndex: -1,
              enrollmentDate: '',
              graduationDate: '',
              majorCourses: ''
            }]
          }
          savedEducationList.value = []
        }
      } else {
        educationList.value = [{
          schoolName: '',
          majorName: '',
          educationLevel: '',
          educationIndex: -1,
          enrollmentDate: '',
          graduationDate: '',
          majorCourses: ''
        }]
        savedEducationList.value = []
      }
      
      if (resume.workExperience && resume.workExperience.trim() !== '') {
        try {
          const parsedWork = JSON.parse(resume.workExperience)
          if (parsedWork.length > 0) {
            workList.value = parsedWork.map(work => ({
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
          if (resume.workCompanyName || resume.workPositionName) {
            workList.value = [{
              workCompanyName: resume.workCompanyName || '',
              workPositionName: resume.workPositionName || '',
              workEntryDate: resume.workEntryDate || '',
              workDepartureDate: resume.workDepartureDate || '',
              workDescription: resume.workDescription || ''
            }]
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
      
      if (resume.projectExperience && resume.projectExperience.trim() !== '') {
        try {
          const parsedProject = JSON.parse(resume.projectExperience)
          if (parsedProject.length > 0) {
            projectList.value = parsedProject.map(project => ({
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
          if (resume.projectName) {
            projectList.value.push({
              projectName: resume.projectName || '',
              projectStartDate: resume.projectStartDate || '',
              projectEndDate: resume.projectEndDate || '',
              projectDescription: resume.projectDescription || '',
              myResponsibilities: resume.myResponsibilities || '',
              projectAchievements: resume.projectAchievements || ''
            })
          } else {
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
      } else {
        projectList.value.push({
          projectName: '',
          projectStartDate: '',
          projectEndDate: '',
          projectDescription: '',
          myResponsibilities: '',
          projectAchievements: ''
        })
      }
      
      resumeForm.value = {
        id: resume.id,
        resumeName: resume.resumeName || '',
        name: resume.name || '',
        gender: resume.gender || '',
        expectedSalary: resume.expectedSalary || '',
        expectedSalaryMin: resume.expectedSalaryMin || '',
        expectedSalaryMax: resume.expectedSalaryMax || '',
        workExperienceYears: resume.workExperienceYears || '',
        education: resume.education || '',
        phone: resume.phone || '',
        email: resume.email || '',
        skills: resume.skills || '',
        selfEvaluation: resume.selfEvaluation || '',
        photoPath: resume.photoPath || '',
        attachmentPath: resume.attachmentPath || '',
        isDefault: resume.isDefault || 0
      }

      salaryIndex.value = salaryOptions.indexOf(resume.expectedSalary)
      genderIndex.value = genderOptions.indexOf(resume.gender)
      experienceIndex.value = experienceOptions.indexOf(resume.workExperienceYears)
      educationIndex.value = educationOptions.indexOf(resume.education)
    } else {
      uni.showToast({
        title: data.message || '获取简历详情失败',
        icon: 'none'
      })
      uni.navigateBack()
    }
  } catch (error) {
    uni.showToast({
      title: '网络错误，请稍后重试',
      icon: 'none'
    })
    uni.navigateBack()
  } finally {
    loading.value = false
  }
}

const handleSalaryChange = (e) => {
  salaryIndex.value = e.detail.value
  resumeForm.value.expectedSalary = salaryOptions[e.detail.value]
  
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

const handleGenderChange = (e) => {
  genderIndex.value = e.detail.value
  resumeForm.value.gender = genderOptions[e.detail.value]
}

const handleExperienceChange = (e) => {
  experienceIndex.value = e.detail.value
  resumeForm.value.workExperienceYears = experienceOptions[e.detail.value]
}

const handleEducationChange = (e) => {
  educationIndex.value = e.detail.value
  resumeForm.value.education = educationOptions[e.detail.value]
}

const addEducationExperience = () => {
  educationList.value.push({
    schoolName: '',
    majorName: '',
    educationLevel: '',
    educationIndex: -1,
    enrollmentDate: '',
    graduationDate: '',
    majorCourses: ''
  })
}

const removeEducationExperience = (index) => {
  educationList.value.splice(index, 1)
}

const cancelEducationExperience = (index) => {
  educationList.value.splice(index, 1)
}

const saveEducationExperience = (index) => {
  const edu = educationList.value[index]
  if (!edu.schoolName || !edu.majorName || !edu.educationLevel) {
    uni.showToast({
      title: '请填写完整的教育经历信息',
      icon: 'none'
    })
    return
  }
  savedEducationList.value.push({ ...edu })
  educationList.value.splice(index, 1)
}

const editEducation = (index) => {
  const edu = savedEducationList.value[index]
  educationList.value.push({ ...edu })
  savedEducationList.value.splice(index, 1)
}

const deleteSavedEducation = (index) => {
  savedEducationList.value.splice(index, 1)
}

const handleEducationLevelChange = (e, index) => {
  educationList.value[index].educationIndex = e.detail.value
  educationList.value[index].educationLevel = educationOptions[e.detail.value]
}

const handleEnrollmentDateChange = (e, index) => {
  educationList.value[index].enrollmentDate = e.detail.value
}

const handleGraduationDateChange = (e, index) => {
  educationList.value[index].graduationDate = e.detail.value
}

const addWorkExperience = () => {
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

const cancelWorkExperience = (index) => {
  workList.value.splice(index, 1)
}

const saveWorkExperience = (index) => {
  const work = workList.value[index]
  if (!work.workCompanyName || !work.workPositionName) {
    uni.showToast({
      title: '请填写完整的工作经历信息',
      icon: 'none'
    })
    return
  }
  savedWorkList.value.push({ ...work })
  workList.value.splice(index, 1)
}

const editWork = (index) => {
  const work = savedWorkList.value[index]
  workList.value.push({ ...work })
  savedWorkList.value.splice(index, 1)
}

const deleteSavedWork = (index) => {
  savedWorkList.value.splice(index, 1)
}

const handleWorkEntryDateChange = (e, index) => {
  workList.value[index].workEntryDate = e.detail.value
}

const handleWorkDepartureDateChange = (e, index) => {
  workList.value[index].workDepartureDate = e.detail.value
}

const addProjectExperience = () => {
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

const cancelProjectExperience = (index) => {
  projectList.value.splice(index, 1)
}

const saveProjectExperience = (index) => {
  const project = projectList.value[index]
  if (!project.projectName) {
    uni.showToast({
      title: '请填写完整的项目经验信息',
      icon: 'none'
    })
    return
  }
  savedProjectList.value.push({ ...project })
  projectList.value.splice(index, 1)
}

const editProject = (index) => {
  const project = savedProjectList.value[index]
  projectList.value.push({ ...project })
  savedProjectList.value.splice(index, 1)
}

const deleteSavedProject = (index) => {
  savedProjectList.value.splice(index, 1)
}

const handleProjectStartDateChange = (e, index) => {
  projectList.value[index].projectStartDate = e.detail.value
}

const handleProjectEndDateChange = (e, index) => {
  projectList.value[index].projectEndDate = e.detail.value
}

const handlePhotoUpload = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0]
      resumeForm.value.photoPath = tempFilePath
    }
  })
}

const removePhoto = () => {
  resumeForm.value.photoPath = ''
}

const handleFileUpload = () => {
  uni.chooseMessageFile({
    count: 1,
    type: 'file',
    extension: ['pdf', 'doc', 'docx'],
    success: (res) => {
      const tempFilePath = res.tempFiles[0].path
      resumeForm.value.attachmentPath = tempFilePath
    }
  })
}

const changeAttachment = () => {
  uni.chooseMessageFile({
    count: 1,
    type: 'file',
    extension: ['pdf', 'doc', 'docx'],
    success: (res) => {
      const tempFilePath = res.tempFiles[0].path
      resumeForm.value.attachmentPath = tempFilePath
    }
  })
}

const getFileName = (path) => {
  const parts = path.split('/')
  return parts[parts.length - 1]
}

const updateResume = async () => {
  if (!resumeForm.value.resumeName || !resumeForm.value.resumeName.trim()) {
    uni.showToast({
      title: '请输入简历名称',
      icon: 'none'
    })
    return
  }

  if (!resumeForm.value.name || !resumeForm.value.name.trim()) {
    uni.showToast({
      title: '请输入姓名',
      icon: 'none'
    })
    return
  }

  loading.value = true

  try {
    const token = uni.getStorageSync('token')
    if (!token) {
      uni.showToast({
        title: '请先登录',
        icon: 'none'
      })
      loading.value = false
      return
    }

    let finalEducationList = []
    let finalWorkList = []
    let finalProjectList = []

    finalEducationList = [...savedEducationList.value, ...educationList.value.filter(edu => edu.schoolName && edu.majorName && edu.educationLevel)]
    finalWorkList = [...savedWorkList.value, ...workList.value.filter(work => work.workCompanyName && work.workPositionName)]
    finalProjectList = [...savedProjectList.value, ...projectList.value.filter(project => project.projectName)]

    const payload = {
      id: resumeForm.value.id,
      resumeName: resumeForm.value.resumeName,
      name: resumeForm.value.name,
      gender: resumeForm.value.gender,
      expectedSalary: resumeForm.value.expectedSalary,
      expectedSalaryMin: resumeForm.value.expectedSalaryMin,
      expectedSalaryMax: resumeForm.value.expectedSalaryMax,
      workExperienceYears: resumeForm.value.workExperienceYears,
      education: resumeForm.value.education,
      phone: resumeForm.value.phone,
      email: resumeForm.value.email,
      skills: resumeForm.value.skills,
      selfEvaluation: resumeForm.value.selfEvaluation,
      educationExperience: JSON.stringify(finalEducationList),
      workExperience: JSON.stringify(finalWorkList),
      projectExperience: JSON.stringify(finalProjectList),
      photoPath: resumeForm.value.photoPath,
      attachmentPath: resumeForm.value.attachmentPath,
      isDefault: resumeForm.value.isDefault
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

    const response = await uni.request({
      url: 'http://localhost:8080/api/resume/update',
      method: 'PUT',
      header: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      data: payload
    })

    const data = response.data

    if (data.code === 200) {
      uni.showToast({
        title: '保存成功',
        icon: 'success'
      })
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    } else {
      uni.showToast({
        title: data.message || '保存失败',
        icon: 'none'
      })
    }
  } catch (error) {
    uni.showToast({
      title: '网络错误，请稍后重试',
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options
  resumeId.value = options.id
  
  if (resumeId.value) {
    fetchResumeDetail()
  } else {
    uni.showToast({
      title: '简历ID不能为空',
      icon: 'none'
    })
    uni.navigateBack()
  }
})
</script>

<style scoped>
.edit-resume-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding-bottom: 120rpx;
}

.form-section {
  margin: 20rpx;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.form-row {
  display: flex;
  gap: 20rpx;
  margin-bottom: 30rpx;
}

.form-row:last-child {
  margin-bottom: 0;
}

.form-row-full {
  margin-bottom: 30rpx;
}

.form-row-full:last-child {
  margin-bottom: 0;
}

.form-item {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.form-item-full {
  display: flex;
  flex-direction: column;
}

.form-label {
  font-size: 28rpx;
  color: #333;
  margin-bottom: 15rpx;
  font-weight: 500;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 20rpx;
  border: 1rpx solid #d9d9d9;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fff;
  box-sizing: border-box;
  line-height: 80rpx;
  text-align: left;
}

.form-picker {
  width: 100%;
  padding: 20rpx;
  border: 1rpx solid #d9d9d9;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fff;
  box-sizing: border-box;
}

.picker-text {
  color: #333;
}

.form-textarea {
  width: 100%;
  min-height: 150rpx;
  padding: 20rpx;
  border: 1rpx solid #d9d9d9;
  border-radius: 8rpx;
  font-size: 28rpx;
  color: #333;
  background-color: #fff;
  box-sizing: border-box;
}

.function-buttons {
  margin: 20rpx;
}

.education-section,
.work-section,
.project-section,
.other-info-section {
  background-color: #fff;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.plus-button {
  width: 60rpx;
  height: 60rpx;
  background-color: #667eea;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  font-weight: bold;
}

.saved-education-list,
.saved-work-list,
.saved-project-list {
  margin-bottom: 30rpx;
}

.saved-education-card,
.saved-work-card,
.saved-project-card {
  background-color: #f8f9fa;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.card-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 15rpx;
  margin-bottom: 15rpx;
}

.title-prefix {
  width: 6rpx;
  height: 30rpx;
  background-color: #667eea;
  border-radius: 3rpx;
}

.card-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}

.card-time {
  font-size: 24rpx;
  color: #666;
}

.card-school,
.card-company,
.card-project {
  font-size: 26rpx;
  color: #333;
  flex: 1;
}

.card-actions {
  display: flex;
  gap: 15rpx;
}

.action-btn {
  font-size: 24rpx;
  padding: 8rpx 16rpx;
  border-radius: 6rpx;
}

.edit-btn {
  color: #03a9f4;
  background-color: #e1f5fe;
}

.delete-btn {
  color: #f44336;
  background-color: #ffebee;
}

.card-content {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  padding-left: 20rpx;
}

.card-label {
  font-size: 24rpx;
  color: #666;
  font-weight: 500;
}

.card-text {
  font-size: 26rpx;
  color: #333;
  line-height: 1.6;
}

.education-form,
.work-form,
.project-form {
  background-color: #f8f9fa;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.bottom-buttons {
  display: flex;
  gap: 15rpx;
  margin-top: 20rpx;
}

.btn {
  padding: 15rpx 30rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
  text-align: center;
}

.btn-cancel {
  background-color: #f5f5f5;
  color: #666;
}

.btn-cancel-section {
  background-color: #fff3cd;
  color: #856404;
}

.btn-save-section {
  background-color: #667eea;
  color: #fff;
}

.photo-upload-section {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.photo-preview {
  position: relative;
  width: 200rpx;
  height: 280rpx;
}

.preview-image {
  width: 100%;
  height: 100%;
  border-radius: 8rpx;
}

.remove-photo-btn {
  position: absolute;
  top: 10rpx;
  right: 10rpx;
  background-color: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 8rpx 16rpx;
  border-radius: 4rpx;
  font-size: 24rpx;
}

.upload-btn-wrapper {
  display: flex;
  align-items: center;
}

.btn-upload {
  background-color: #667eea;
  color: #fff;
  padding: 20rpx 40rpx;
  border-radius: 8rpx;
  font-size: 28rpx;
}

.attachment-inline {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.attachment-text {
  font-size: 26rpx;
  color: #333;
  flex: 1;
}

.btn-small {
  background-color: #667eea;
  color: #fff;
  padding: 15rpx 30rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
}

.save-section {
  margin: 40rpx 20rpx;
}

.save-button {
  width: 92%;
  padding: 30rpx;
  background-color: #667eea;
  border-radius: 60rpx;
  text-align: center;
  box-shadow: 0 4rpx 15rpx rgba(102, 126, 234, 0.3);
}

.save-button.disabled {
  background-color: #ccc;
  box-shadow: none;
}

.save-text {
  font-size: 32rpx;
  color: #fff;
  font-weight: 500;
}
</style>
