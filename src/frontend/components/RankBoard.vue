<template>
  <div class="rank-board-container">
    <!-- 顶部工具栏 -->
  <div class="toolbar">
    <h1 class="title">从夯到拉排名器</h1>
    <div class="toolbar-buttons">
      <button class="custom-btn primary-btn" @click="handleSave">
        <el-icon><Save /></el-icon>保存
      </button>
      <button class="custom-btn" @click="handleLoad">
        <el-icon><FolderOpened /></el-icon>加载
      </button>
    </div>
  </div>

    <!-- 主体内容区域 -->
    <div class="main-content">
      <!-- 左侧排名区域（3/4屏幕） -->
      <div class="rank-area">
        <div 
          v-for="level in rankLevels" 
          :key="level.id"
          class="rank-level"
          :style="{ backgroundColor: level.color }"
          @dragover.prevent
          @drop="handleDrop($event, level.id)"
        >
          <div class="rank-title" :style="{ color: level.textColor }">
            {{ level.name }}
          </div>
          <div class="rank-images-container">
            <div 
              v-for="row in getRankRows(level.id)" 
              :key="row"
              class="rank-row"
            >
              <div 
                v-for="image in getImagesInRank(level.id, row)" 
                :key="image.id"
                class="rank-image"
                :style="{ height: `${rowHeight / (getMaxRows(level.id) || 1)}px` }"
                draggable="true"
                @dragstart="handleDragStart($event, image)"
                @click="handleImageClick(image)"
              >
                <img :src="getImageUrl(image)" alt="" />
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧图片区域 -->
      <div class="image-area">
        <div class="image-area-header">
          <h3>待排名图片</h3>
          <div class="image-area-actions">
            <el-upload
                class="upload-btn"
                :multiple="true"
                :auto-upload="false"
                :on-change="handleFileChange"
                :file-list="fileList"
                accept="image/*"
                list-type="picture-card"
              >
                <button class="custom-btn upload-btn">
                  <el-icon><Upload /></el-icon>导入图片
                </button>
                <template #file="{ file }">
                  <div>
                    <img :src="file.url" alt="" />
                    <div class="el-upload-list__item-actions">
                      <span @click="handleFileRemove(file)">
                        <el-icon><Delete /></el-icon>
                      </span>
                    </div>
                  </div>
                </template>
              </el-upload>
              <button 
                class="custom-btn success-btn" 
                @click="addFilesToImages" 
                :disabled="fileList.length === 0"
              >
                <el-icon><Check /></el-icon>确认导入
              </button>
          </div>
        </div>
        
        <!-- 图片列表视图 -->
        <div class="image-list">
          <div 
            v-for="image in unrankedImages" 
            :key="image.id"
            class="image-item"
            :class="{ 'image-item-active': selectedImage?.id === image.id }"
            draggable="true"
            @dragstart="handleDragStart($event, image)"
            @click="handleImageClick(image)"
          >
            <img :src="getImageUrl(image)" alt="" />
          </div>
        </div>
      </div>
    </div>

    <!-- 图片详情模态窗口 -->
    <div 
      class="image-modal-overlay" 
      v-if="isImageEnlarged"
      @click="handleCloseEnlargedImage"
    >
      <div class="image-modal" @click.stop>
        <div class="image-modal-header">
          <h3>图片详情</h3>
          <div class="image-modal-actions">
            <button 
              class="custom-btn"
              @click="handleCloseEnlargedImage"
            >
              关闭
            </button>
            <button 
              class="custom-btn danger-btn"
              @click="handleDeleteImage"
              v-if="selectedImage"
            >
              <el-icon><Delete /></el-icon>删除图片
            </button>
          </div>
        </div>
        <div class="image-modal-body">
          <img 
            v-if="selectedImage" 
            :src="getImageUrl(selectedImage)" 
            alt=""
            class="modal-image"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { Document as Save, FolderOpened, Upload, Delete, Check } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Image } from '../types'
import { RANK_LEVELS } from '../types'
import type { UploadFile } from 'element-plus'
import { projectApi, imageApi } from '../api'

// 排名级别
const rankLevels = RANK_LEVELS

// 图片数据
const images = ref<Image[]>([])

// 当前选中的图片
const selectedImage = ref<Image | null>(null)

// 是否放大显示图片
const isImageEnlarged = ref(false)

// 行高
const rowHeight = ref(100)

// 文件列表（用于上传组件）
const fileList = ref<UploadFile[]>([])

// 计算属性：未排名的图片
const unrankedImages = computed(() => {
  return images.value.filter(img => !img.isInRank)
})

// 获取排名行中的图片
const getImagesInRank = (rankLevel: number, rowPosition: number) => {
  return images.value.filter(img => 
    img.isInRank === true && 
    img.rankLevel === rankLevel && 
    img.rowPosition === rowPosition
  ).sort((a, b) => (a.position || 0) - (b.position || 0))
}

// 获取排名级别的行数
const getMaxRows = (rankLevel: number) => {
  const rankImages = images.value.filter(img => 
    img.isInRank === true && img.rankLevel === rankLevel
  )
  if (rankImages.length === 0) return 0
  return Math.max(...rankImages.map(img => img.rowPosition || 1))
}

// 获取排名级别的所有行
const getRankRows = (rankLevel: number) => {
  const maxRows = getMaxRows(rankLevel)
  return maxRows > 0 ? Array.from({ length: maxRows }, (_, i) => i + 1) : [1]
}

// 获取图片URL
const getImageUrl = (image: Image) => {
  // 如果是本地数据URL，直接返回；否则添加服务器前缀
  if (image.fileUrl.startsWith('data:')) {
    return image.fileUrl
  }
  return `http://localhost:8080${image.fileUrl}`
}

// 处理图片点击
const handleImageClick = (image: Image) => {
  selectedImage.value = image
  isImageEnlarged.value = true
}

// 关闭放大图片
const handleCloseEnlargedImage = () => {
  isImageEnlarged.value = false
}

// 处理删除图片
const handleDeleteImage = () => {
  if (!selectedImage.value) return
  
  // 确认删除
  if (confirm('确定要删除这张图片吗？')) {
    const imageId = selectedImage.value.id
    const imageIndex = images.value.findIndex(img => img.id === imageId)
    
    if (imageIndex !== -1) {
      // 如果图片在排名中，需要更新其他图片的位置
      const image = selectedImage.value
      if (image.isInRank && image.rankLevel !== null) {
        const rankLevel = image.rankLevel
        const rowPosition = image.rowPosition
        const position = image.position
        
        // 更新同排名中其他图片的位置
        images.value.forEach(img => {
          if (img.isInRank && img.rankLevel === rankLevel && img.id !== imageId) {
            // 如果在同一行且位置在删除图片之后，位置减1
            if (img.rowPosition === rowPosition && img.position! > position!) {
              img.position = img.position! - 1
            }
          }
        })
      }
      
      // 从图片列表中删除
      images.value.splice(imageIndex, 1)
      
      // 关闭图片详情视图
      isImageEnlarged.value = false
      selectedImage.value = null
      
      // 显示删除成功提示
      ElMessage.success('图片删除成功！')
    }
  }
}

// 处理拖拽开始
const handleDragStart = (event: DragEvent, image: Image) => {
  if (event.dataTransfer) {
    event.dataTransfer.setData('imageId', image.id?.toString() || '')
  }
}

// 处理放置图片
const handleDrop = (event: DragEvent, rankLevel: number) => {
  event.preventDefault()
  if (event.dataTransfer) {
    const imageId = event.dataTransfer.getData('imageId')
    if (imageId) {
      const image = images.value.find(img => img.id?.toString() === imageId)
      if (image) {
        const oldRankLevel = image.rankLevel
        const oldRowPosition = image.rowPosition
        const oldPosition = image.position
        
        // 从原排名中移除（如果有）
        if (oldRankLevel !== null && oldRankLevel !== undefined) {
          const oldRankImages = images.value.filter(img => 
            img.isInRank === true && 
            img.rankLevel === oldRankLevel && 
            img.id !== image.id
          )
          
          // 更新原排名中图片的位置
          oldRankImages.forEach(img => {
            if (img.rowPosition === oldRowPosition && img.position! > oldPosition!) {
              img.position = img.position! - 1
            }
          })
          
          // 重新整理原排名的行数
          let maxRows = Math.max(...oldRankImages.map(img => img.rowPosition || 1), 0)
          for (let row = 1; row <= maxRows; row++) {
            const rowImages = oldRankImages.filter(img => img.rowPosition === row)
            if (rowImages.length === 0) {
              // 如果当前行没有图片，将所有大于当前行的行号减1
              oldRankImages.forEach(img => {
                if (img.rowPosition! > row) {
                  img.rowPosition = img.rowPosition! - 1
                }
              })
              maxRows--
              row--
            }
          }
        }
        
        // 计算目标排名的行数和位置
        const rankImages = images.value.filter(img => 
          img.isInRank === true && 
          img.rankLevel === rankLevel && 
          img.id !== image.id
        )
        
        // 计算最大行数
        const maxRows = Math.max(...rankImages.map(img => img.rowPosition || 1), 0)
        
        // 计算当前行的图片数量
        const targetRow = maxRows || 1
        const currentRowImages = rankImages.filter(img => img.rowPosition === targetRow)
        
        // 设置图片的排名信息
        image.isInRank = true
        image.rankLevel = rankLevel
        image.rowPosition = targetRow
        image.position = currentRowImages.length + 1
        
        // 如果当前行图片数量超过3个，增加新行并重新分配图片
        const maxImagesPerRow = 3
        if (currentRowImages.length >= maxImagesPerRow) {
          // 计算新的行数
          const newImagesCount = rankImages.length + 1
          const newMaxRows = Math.ceil(newImagesCount / maxImagesPerRow)
          
          // 重新分配图片到新的行
          let currentPosition = 1
          for (let row = 1; row <= newMaxRows; row++) {
            const imagesInRow = Math.min(maxImagesPerRow, newImagesCount - (row - 1) * maxImagesPerRow)
            
            // 更新当前行的图片位置
            for (let i = 0; i < imagesInRow; i++) {
              const imgToUpdate = rankImages.find(img => 
                img.isInRank === true && 
                img.rankLevel === rankLevel && 
                ((img.rowPosition! - 1) * maxImagesPerRow + img.position!) === currentPosition
              )
              if (imgToUpdate) {
                imgToUpdate.rowPosition = row
                imgToUpdate.position = i + 1
              }
              currentPosition++
            }
          }
          
          // 更新新图片的位置
          image.rowPosition = newMaxRows
          image.position = newImagesCount % maxImagesPerRow || maxImagesPerRow
        }
      }
    }
  }
}

// 处理文件选择
const handleFileChange = (file: UploadFile, newFileList: UploadFile[]) => {
  // 更新文件列表
  fileList.value = newFileList
  
  // 预览图片
  if (file.raw) {
    const reader = new FileReader()
    reader.onload = (e) => {
      if (e.target?.result) {
        file.url = e.target.result as string
      }
    }
    reader.readAsDataURL(file.raw as Blob)
  }
}

// 处理文件移除
const handleFileRemove = (file: UploadFile) => {
  // 从文件列表中移除
  fileList.value = fileList.value.filter(f => f.uid !== file.uid)
  
  // 如果图片已经添加到images中，也需要移除
  if (file.url) {
    const imageIndex = images.value.findIndex(img => img.fileUrl === file.url)
    if (imageIndex !== -1) {
      images.value.splice(imageIndex, 1)
    }
  }
}

// 添加所有选中的图片到图片列表
const addFilesToImages = () => {
  const newImages: Image[] = fileList.value.map((f, index) => ({
    id: Date.now() + index,
    fileName: f.name || '未命名图片',
    filePath: '',
    fileUrl: f.url || '',
    projectId: 1, // 临时项目ID
    rankLevel: null,
    position: null,
    rowPosition: null,
    isInRank: false
  }))
  
  images.value = [...images.value, ...newImages]
  // 清空文件列表
  fileList.value = []
}

// 处理保存
const handleSave = async () => {
  try {
    // 创建一个新的排名项目
    const projectName = prompt('请输入排名名称：')
    if (!projectName) return
    
    // 保存项目
    const projectId = await projectApi.create({
      name: projectName,
      description: '从夯到拉排名'
    })
    
    // 保存所有图片数据
    const imagesToSave = images.value.map(img => ({
      ...img,
      projectId: projectId.data
    }))
    
    await imageApi.batchUpdate(imagesToSave)
    
    ElMessage.success('保存成功！')
  } catch (error) {
    console.error('保存失败：', error)
    ElMessage.error('保存失败，请重试')
  }
}

// 处理加载
const handleLoad = async () => {
  try {
    // 获取所有项目
    const projects = await projectApi.getAll()
    
    if (projects.data.length === 0) {
      ElMessage.info('没有找到保存的排名')
      return
    }
    
    // 显示项目列表供选择
    const projectOptions = projects.data.map(p => p.name)
    const selectedIndex = prompt(`请选择要加载的排名：\n${projectOptions.map((name, index) => `${index + 1}. ${name}`).join('\n')}`)
    
    if (!selectedIndex) return
    
    const index = parseInt(selectedIndex) - 1
    if (index < 0 || index >= projects.data.length) {
      ElMessage.error('无效的选择')
      return
    }
    
    const selectedProject = projects.data[index]
    
    if (!selectedProject || !selectedProject.id) {
      ElMessage.error('项目数据无效')
      return
    }
    
    // 加载项目图片
    const imagesData = await imageApi.getByProjectId(selectedProject.id)
    images.value = imagesData.data
    
    // 重置选择状态
    selectedImage.value = null
    isImageEnlarged.value = false
    
    ElMessage.success('加载成功！')
  } catch (error) {
    console.error('加载失败：', error)
    ElMessage.error('加载失败，请重试')
  }
}
</script>

<style scoped>
.rank-board-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #000;
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  overflow: hidden;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

/* 顶部工具栏 */
.toolbar {
  height: 60px;
  background-color: #1a1a1a;
  border-bottom: 1px solid #333;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  z-index: 10;
  position: relative;
}

.title {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #fff;
}

.toolbar-buttons {
  display: flex;
  gap: 10px;
  align-items: center;
}

.upload-btn {
  display: inline-block;
}

/* 确保按钮可见 */
.custom-btn {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  color: #333;
  border-radius: 4px;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  transition: all 0.3s;
}

.custom-btn:hover {
  background-color: #f5f7fa;
  border-color: #c6e2ff;
}

.custom-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.primary-btn {
  background-color: #409eff;
  color: #fff;
  border-color: #409eff;
}

.primary-btn:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

.success-btn {
  background-color: #67c23a;
  color: #fff;
  border-color: #67c23a;
}

.success-btn:hover {
  background-color: #85ce61;
  border-color: #85ce61;
}

.danger-btn {
  background-color: #f56c6c;
  color: #fff;
  border-color: #f56c6c;
}

.danger-btn:hover {
  background-color: #f78989;
  border-color: #f78989;
}

.upload-btn .custom-btn {
  margin-top: 5px;
}

/* 放大图片视图头部 */
.enlarged-image-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #333;
}

.enlarged-image-header h3 {
  margin: 0;
  font-size: 16px;
  color: #fff;
}

.enlarged-image-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

/* 主体内容区域 */
.main-content {
  flex: 1;
  display: flex;
  overflow: hidden;
  width: 100%;
  height: calc(100vh - 60px); /* 减去工具栏高度 */
}

/* 左侧排名区域 */
.rank-area {
  flex: 3;
  min-width: 0;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.rank-level {
  flex: 1;
  min-height: 120px;
  display: flex;
  border-bottom: 1px solid #ddd;
  position: relative;
  overflow: hidden;
}

.rank-title {
  width: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  border-right: 1px solid #ddd;
}

.rank-images-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.rank-row {
  display: flex;
  gap: 10px;
  padding: 10px;
  overflow-x: auto;
}

.rank-image {
  min-width: 100px;
  cursor: grab;
  transition: transform 0.2s;
  overflow: hidden;
}

.rank-image:hover {
  transform: scale(1.05);
}

.rank-image:active {
  cursor: grabbing;
}

.rank-image img {
  width: auto;
  height: 100%;
  object-fit: contain;
  border-radius: 4px;
}

/* 右侧图片区域 */
.image-area {
  flex: 1;
  min-width: 250px; /* 增加最小宽度 */
  height: 100%;
  background-color: #1a1a1a;
  border-left: 1px solid #333;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  flex-shrink: 0;
}

.image-area-header {
  padding: 15px;
  border-bottom: 1px solid #333;
}

.image-area-header h3 {
  margin: 0;
  font-size: 16px;
  color: #fff;
}

.image-list {
  flex: 1;
  padding: 15px;
  overflow-y: auto;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.image-item {
  width: 100%;
  aspect-ratio: 1;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  overflow: hidden;
  border-radius: 4px;
  border: 2px solid transparent;
}

.image-item:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.image-item-active {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

/* 放大图片样式 */


.enlarged-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

/* 图片详情模态窗口样式 */
.image-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.image-modal {
  background-color: #1a1a1a;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
  width: 80%;
  max-width: 800px;
  height: 80%;
  max-height: 600px;
  display: flex;
  flex-direction: column;
}

.image-modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #333;
}

.image-modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #fff;
}

.image-modal-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.image-modal-body {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  overflow: hidden;
}

.modal-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  border-radius: 4px;
}

.image-area-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  flex-wrap: wrap;
  gap: 10px;
  border-bottom: 1px solid #333;
}

.image-area-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.image-area-header h3 {
  margin: 0;
  font-size: 16px;
  color: #fff;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .rank-title {
    width: 80px;
    font-size: 16px;
  }
}

@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
  }
  
  .rank-area {
    width: 100%;
    height: 70%;
    min-height: 400px;
  }
  
  .image-area {
    width: 100%;
    height: 30%;
    min-height: 200px;
  }
  
  .image-list {
    grid-template-columns: repeat(4, 1fr);
  }
  
  .rank-title {
    width: 60px;
    font-size: 14px;
  }
  
  .toolbar {
    padding: 0 10px;
  }
  
  .title {
    font-size: 20px;
  }
}
</style>