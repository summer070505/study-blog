<template>
  <div class="edit-container">
    <!-- 顶部导航 -->
    <div class="top-nav">
      <el-page-header @back="goBack">
        <template #content>
          <span class="breadcrumb-text">编辑学习成果</span>
        </template>
      </el-page-header>
    </div>

    <el-row :gutter="20" class="main-layout">
      <el-col :xs="24" :sm="24" :md="17" :lg="17">
        <el-card class="header-card" shadow="never">
          <h1 class="article-title">{{ article.title }}</h1>
          <div class="meta-bar">
            <div class="meta-item">
              <el-icon><Clock /></el-icon>
              <span>{{ formatDate(article.createTime) }}</span>
            </div>
            <div class="meta-item">
              <el-tag size="small" type="primary" effect="plain">
                {{ getCategoryLabel(article.category) }}
              </el-tag>
            </div>
            <el-button @click="toggleLike" link size="small">
              <el-icon :color="isLiked ? '#409eff' : ''">
                <ThumbUp />
              </el-icon>
              {{ likesCount }} 点赞
            </el-button>
            <!-- 收藏（星星图标） -->
            <div class="meta-item favorite-area">
              <el-button @click="toggleFavorite" link size="small">
                <el-icon :color="isFavorited ? '#f5a623' : ''">
                  <Star />
                </el-icon>
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
            </div>
            <div class="meta-item">
              <el-icon><View /></el-icon>
              <span>{{ article.views || 0 }} 阅读</span>
            </div>
          </div>
        </el-card>


        <el-card class="content-card" shadow="hover">
          <div v-if="article.coverImage" class="cover-container">
            <img :src="article.coverImage" alt="封面" />
          </div>
          <div class="article-body" v-html="article.content"></div>
        </el-card>

        <!-- 附件下载卡片 -->
        <el-card v-if="article.attachment" class="attachment-card" shadow="never">
          <template #header>
            <span>附件下载</span>
          </template>
          <div class="attachment-content">
            <el-icon><Paperclip /></el-icon>
            <a :href="article.attachment" target="_blank" rel="noopener noreferrer">点击下载附件</a>
            <span class="file-name">{{ getFileName(article.attachment) }}</span>
          </div>
        </el-card>

        <!-- 评论区 -->
        <el-card class="comment-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>评论 ({{ comments.length }})</span>
            </div>
          </template>
          <div class="comment-input">
            <el-input v-model="newComment" type="textarea" :rows="3" placeholder="写下你的评论..." />
            <div class="comment-actions">
              <el-button type="primary" @click="submitComment" :loading="commentSubmitting">发表评论</el-button>
            </div>
          </div>
          <div class="comment-list">
            <div v-for="comment in commentTree" :key="comment.id" class="comment-item">
              <div class="comment-avatar">
                <el-avatar :size="36" :src="comment.userAvatar || defaultAvatar" />
              </div>
              <div class="comment-content">
                <div class="comment-meta">
                  <span class="comment-author">{{ comment.username || '匿名' }}</span>
                  <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
                  <el-button v-if="canDelete(comment)" type="text" class="delete-btn" @click="handleDeleteComment(comment.id)" :loading="deletingCommentId === comment.id">删除</el-button>
                </div>
                <div class="comment-text">{{ comment.content }}</div>
                <div class="comment-actions">
                  <el-button type="text" @click="showReplyInput(comment.id)">回复</el-button>
                </div>
                <div v-if="replyTarget === comment.id" class="reply-input">
                  <el-input v-model="replyContent" type="textarea" :rows="2" placeholder="写下你的回复..." />
                  <div class="reply-actions">
                    <el-button size="small" @click="cancelReply">取消</el-button>
                    <el-button type="primary" size="small" @click="submitReply(comment.id)" :loading="submittingReply">回复</el-button>
                  </div>
                </div>
                <div v-if="comment.children && comment.children.length" class="replies">
                  <div v-for="reply in comment.children" :key="reply.id" class="reply-item">
                    <div class="reply-avatar">
                      <el-avatar :size="28" :src="reply.userAvatar || defaultAvatar" />
                    </div>
                    <div class="reply-content">
                      <div class="reply-meta">
                        <span class="reply-author">{{ reply.username || '匿名' }}</span>
                        <span class="reply-time">{{ formatDate(reply.createTime) }}</span>
                        <el-button v-if="canDelete(reply)" type="text" class="delete-btn" @click="handleDeleteComment(reply.id)" :loading="deletingCommentId === reply.id">删除</el-button>
                      </div>
                      <div class="reply-text">{{ reply.content }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            <el-empty v-if="commentTree.length === 0" description="暂无评论，快来抢沙发~" :image-size="60" />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="7" :lg="7" class="sidebar-col">
        <el-card class="author-card" shadow="hover">
          <div class="author-info">
            <el-avatar :size="80" :src="article.authorAvatar || defaultAvatar" />
            <h3>{{ article.authorName || '未知作者' }}</h3>
            <!-- 关注按钮（仅当不是当前用户时显示） -->
            <div v-if="currentUser && currentUser.id !== article.userId" class="follow-btn">
              <el-button
                  :type="isFollowing ? 'danger' : 'primary'"
                  :plain="!isFollowing"
                  size="small"
                  @click="toggleFollow"
              >
                {{ isFollowing ? '已关注' : '关注' }}
              </el-button>
              <el-button
                  type="info"
                  plain
                  size="small"
                  @click="sendMessage"
              >
                <el-icon><ChatDotRound /></el-icon>
                发私信
              </el-button>
            </div>
          </div>
        </el-card>
        <el-card class="related-card" shadow="hover">
          <template #header>
            <span>相关文章</span>
          </template>
          <div v-if="relatedArticles.length === 0" class="related-empty">暂无相关文章</div>
          <div v-else class="related-list">
            <div v-for="item in relatedArticles" :key="item.id" class="related-item" @click="goToDetail(item.id)">
              <span class="related-link">{{ item.title }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock ,View, ChatDotRound ,Paperclip} from '@element-plus/icons-vue'
import articleApi from '@/api/article'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { watch } from 'vue'
import followApi from '@/api/follow'

const route = useRoute()
const router = useRouter()

// 文章相关
const article = ref({})
const relatedArticles = ref([])
const likesCount = ref(0)
const isLiked = ref(false)
const isFavorited = ref(false)

const sendMessage = () => {
  if (!article.value.userId) {
    ElMessage.error('无法获取作者信息，请刷新重试')
    return
  }
  router.push(`/my/messages/chat/${article.value.userId}`)
}

// 评论相关
const comments = ref([])
const commentTree = ref([])
const newComment = ref('')
const commentSubmitting = ref(false)
const deletingCommentId = ref(null)
const replyTarget = ref(null)
const replyContent = ref('')
const submittingReply = ref(false)

const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const articleId = computed(() => route.params.id)

const currentUser = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : null
})

const canDelete = (comment) => {
  const user = currentUser.value
  if (!user) return false
  return comment.userId === user.id || user.role === 'ADMIN'
}


const fetchDetail = async () => {
  try {
    const res = await articleApi.getById(articleId.value)
    if (res.code === 200) {
      article.value = res.data
      await fetchRelated()
      // 文章数据加载完成后，再获取关注状态和统计
      await fetchFollowStatus()
      await fetchFollowStats()
    }
  } catch (error) {
    ElMessage.error('加载文章失败')
  }
}

const fetchRelated = async () => {
  if (!article.value.category || article.value.category === 'ALL') return
  try {
    const res = await articleApi.getByCategory(article.value.category)
    if (res.code === 200) {
      relatedArticles.value = res.data.filter(a => a.id !== article.value.id).slice(0, 5)
    }
  } catch (error) {
    console.error('加载相关文章失败', error)
  }
}

// 从URL中提取文件名
const getFileName = (url) => {
  if (!url) return ''
  return url.substring(url.lastIndexOf('/') + 1)
}

// 点赞相关
const fetchLikesCount = async () => {
  try {
    const res = await articleApi.getLikeCount(articleId.value)
    if (res.code === 200) likesCount.value = res.data
  } catch (error) {
    console.error('获取点赞数失败', error)
  }
}

const fetchLikeStatus = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    isLiked.value = false
    return
  }
  try {
    const res = await articleApi.getLikeStatus(articleId.value)
    if (res.code === 200) isLiked.value = res.data
  } catch (error) {
    console.error('获取点赞状态失败', error)
  }
}

const toggleLike = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    return
  }
  const prevLiked = isLiked.value
  const prevCount = likesCount.value
  isLiked.value = !prevLiked
  likesCount.value = isLiked.value ? prevCount + 1 : prevCount - 1
  try {
    const res = await articleApi.toggleLike(articleId.value)
    if (res.code !== 200) throw new Error(res.msg)
  } catch (error) {
    isLiked.value = prevLiked
    likesCount.value = prevCount
    ElMessage.error('操作失败，请重试')
  }
}

// 收藏相关
const fetchFavoriteStatus = async () => {
  const token = localStorage.getItem('token')
  if (!token) return
  try {
    const res = await articleApi.getFavoriteStatus(articleId.value)
    if (res.code === 200) isFavorited.value = res.data
  } catch (error) {
    console.error('获取收藏状态失败', error)
  }
}

const toggleFavorite = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    return
  }
  const prev = isFavorited.value
  isFavorited.value = !prev
  try {
    const res = await articleApi.toggleFavorite(articleId.value)
    if (res.code !== 200) throw new Error(res.msg)
    ElMessage.success(prev ? '已取消收藏' : '收藏成功')
  } catch (error) {
    isFavorited.value = prev
    ElMessage.error('操作失败，请重试')
  }
}

// 评论功能
const fetchComments = async () => {
  try {
    const res = await articleApi.getComments(articleId.value)
    if (res.code === 200) {
      comments.value = res.data
      buildCommentTree()
    }
  } catch (error) {
    console.error('加载评论失败', error)
  }
}

const buildCommentTree = () => {
  const map = new Map()
  const roots = []
  comments.value.forEach(c => {
    map.set(c.id, { ...c, children: [] })
  })
  comments.value.forEach(c => {
    const node = map.get(c.id)
    if (c.parentId && map.has(c.parentId)) {
      map.get(c.parentId).children.push(node)
    } else {
      roots.push(node)
    }
  })
  roots.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
  commentTree.value = roots
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    return
  }
  commentSubmitting.value = true
  try {
    const res = await articleApi.addComment(articleId.value, newComment.value.trim())
    if (res.code === 200) {
      ElMessage.success('评论成功')
      newComment.value = ''
      await fetchComments()
    } else {
      ElMessage.error(res.msg || '评论失败')
    }
  } catch (error) {
    ElMessage.error('评论失败，请重试')
  } finally {
    commentSubmitting.value = false
  }
}

const showReplyInput = (commentId) => {
  replyTarget.value = commentId
  replyContent.value = ''
}

const cancelReply = () => {
  replyTarget.value = null
  replyContent.value = ''
}

const submitReply = async (parentId) => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  submittingReply.value = true
  try {
    const res = await articleApi.replyComment(articleId.value, parentId, { content: replyContent.value.trim() })
    if (res.code === 200) {
      ElMessage.success('回复成功')
      cancelReply()
      await fetchComments()
    } else {
      ElMessage.error(res.msg || '回复失败')
    }
  } catch (error) {
    ElMessage.error('回复失败，请重试')
  } finally {
    submittingReply.value = false
  }
}

const handleDeleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const user = currentUser.value
    if (!user) {
      ElMessage.error('请先登录')
      return
    }
    deletingCommentId.value = commentId
    const res = await articleApi.deleteComment(commentId, user.role)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      await fetchComments()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  } finally {
    deletingCommentId.value = null
  }
}

const goBack = () => router.back()
const goToDetail = (id) => router.push(`/article/${id}`)

const formatDate = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm') : ''
const getCategoryLabel = (val) => {
  const map = {
    COURSE_PROJECT: '课程项目',
    RESEARCH_PAPER: '科研论文',
    COMPETITION_AWARD: '竞赛获奖',
    INTERNSHIP_EXPERIENCE: '实习经历',
    SKILL_CERTIFICATE: '技能证书',
    ALL: '全部'
  }
  return map[val] || val
}

// 关注相关
const isFollowing = ref(false)
const followerCount = ref(0)
const followeeCount = ref(0)

// 获取关注状态和统计数据
const fetchFollowStatus = async () => {
  if (!currentUser.value || currentUser.value.id === article.value.userId) return
  if (!article.value.userId) return
  try {
    const res = await followApi.getStatus(article.value.userId)
    if (res.code === 200) isFollowing.value = res.data
  } catch (error) {
    console.error('获取关注状态失败', error)
  }
}

const fetchFollowStats = async () => {
  if (!article.value.userId) return
  try {
    const res = await followApi.getStats(article.value.userId)
    if (res.code === 200) {
      followerCount.value = res.data.followerCount
      followeeCount.value = res.data.followeeCount
    }
  } catch (error) {
    console.error('获取关注统计失败', error)
  }
}

// 切换关注
const toggleFollow = async () => {
  if (!currentUser.value) {
    ElMessage.warning('请先登录')
    return
  }
  const previous = isFollowing.value
  isFollowing.value = !previous
  try {
    const res = await followApi.toggle(article.value.userId)
    if (res.code !== 200) throw new Error(res.msg)
    // 更新统计数据
    if (isFollowing.value) {
      followerCount.value++
    } else {
      followerCount.value--
    }
    ElMessage.success(isFollowing.value ? '关注成功' : '取消关注')
  } catch (error) {
    isFollowing.value = previous
    ElMessage.error('操作失败，请重试')
  }
}

// 跳转到关注列表页面（暂留占位）
const goToFollowList = (type) => {
  // 后续实现
  router.push(`/user/${article.value.userId}/${type}`)
}

onMounted(() => {
  fetchDetail()
  fetchLikesCount()
  fetchLikeStatus()
  fetchFavoriteStatus()
  fetchComments()
  // 不再直接调用 fetchFollowStatus/fetchFollowStats，因为已在 fetchDetail 中调用
})

watch(articleId, () => {
  fetchDetail()
  fetchLikesCount()
  fetchLikeStatus()
  fetchFavoriteStatus()
  fetchComments()
  // 同样移除
})
</script>

<style scoped>
/* 全局容器 */
.edit-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 顶部导航 */
.top-nav {
  margin-bottom: 24px;
}
.breadcrumb-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.top-nav :deep(.el-page-header) {
  --el-page-header-text-color: #A67C52;
}
.top-nav :deep(.el-page-header:hover) {
  --el-page-header-text-color: #8B5E3C;
}

/* 主布局 */
.main-layout {
  margin-top: 0;
}

/* 通用卡片样式 - 磨砂玻璃效果 */
.header-card,
.content-card,
.attachment-card,
.comment-card,
.author-card,
.related-card {
  background-color: rgba(247, 243, 233, 0.9);
  backdrop-filter: blur(4px);
  border-radius: 32px;
  border: none;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  margin-bottom: 24px;
  transition: transform 0.3s, box-shadow 0.3s;
}
.header-card:hover,
.content-card:hover,
.attachment-card:hover,
.comment-card:hover,
.author-card:hover,
.related-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 20px 35px rgba(0, 0, 0, 0.15);
}

/* 卡片头部 */
.comment-card :deep(.el-card__header),
.related-card :deep(.el-card__header) {
  background-color: transparent;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 16px 20px;
  font-weight: 600;
  color: #333;
}
.attachment-card :deep(.el-card__header) {
  background-color: transparent;
  border-bottom: 1px solid rgba(166, 124, 82, 0.2);
  padding: 16px 20px;
  font-weight: 600;
  color: #333;
}

/* 卡片主体内边距 */
.header-card :deep(.el-card__body),
.content-card :deep(.el-card__body),
.attachment-card :deep(.el-card__body),
.comment-card :deep(.el-card__body),
.author-card :deep(.el-card__body),
.related-card :deep(.el-card__body) {
  padding: 24px;
}

/* 文章标题 */
.article-title {
  margin: 0 0 20px;
  font-size: 28px;
  font-weight: 700;
  color: #333;
  line-height: 1.3;
}

/* 元信息栏 */
.meta-bar {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #8B5E3C;
  font-size: 14px;
  flex-wrap: wrap;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.meta-bar .el-button.is-link {
  color: #8B5E3C;
}
.meta-bar .el-button.is-link:hover {
  color: #A67C52;
}
.meta-bar .el-tag {
  background-color: rgba(166, 124, 82, 0.15);
  border: none;
  color: #A67C52;
  border-radius: 20px;
  font-weight: 500;
}

/* 封面图 */
.cover-container {
  width: 100%;
  height: 300px;
  overflow: hidden;
  border-radius: 24px;
  margin-bottom: 30px;
  background-color: #e0e0e0;
}
.cover-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 文章正文 */
.article-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  padding: 10px 0;
}
:deep(.article-body img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 0 auto;
  border-radius: 16px;
}
:deep(.article-body p) {
  margin-bottom: 1em;
}

/* 附件卡片 */
.attachment-content {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: #A67C52;
}
.attachment-content a {
  color: #A67C52;
  text-decoration: none;
  font-weight: 500;
}
.attachment-content a:hover {
  color: #8B5E3C;
  text-decoration: underline;
}
.attachment-content .file-name {
  color: #8B5E3C;
  font-size: 12px;
}

/* 评论区 */
.comment-input {
  margin-bottom: 24px;
}
.comment-input :deep(.el-textarea__inner) {
  border-radius: 24px;
  border: 1px solid rgba(166, 124, 82, 0.3);
  background-color: rgba(255, 255, 255, 0.8);
  transition: all 0.2s;
}
.comment-input :deep(.el-textarea__inner:focus) {
  border-color: #A67C52;
  box-shadow: 0 0 0 1px #A67C52;
}
.comment-actions {
  margin-top: 12px;
  text-align: right;
}
.comment-actions .el-button--primary {
  background-color: #A67C52;
  border-color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
}
.comment-actions .el-button--primary:hover {
  background-color: #8B5E3C;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(166, 124, 82, 0.3);
}

/* 评论列表 */
.comment-list {
  margin-top: 16px;
}
.comment-item {
  display: flex;
  gap: 14px;
  margin-bottom: 24px;
  border-bottom: 1px solid rgba(166, 124, 82, 0.15);
  padding-bottom: 20px;
}
.comment-avatar {
  flex-shrink: 0;
}
.comment-content {
  flex: 1;
}
.comment-meta {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}
.comment-author {
  font-weight: 600;
  color: #333;
}
.comment-time {
  font-size: 12px;
  color: #8B5E3C;
}
.delete-btn {
  margin-left: 8px;
  color: #f56c6c !important;
  font-size: 12px;
}
.delete-btn:hover {
  color: #f56c6c !important;
  opacity: 0.8;
}
.comment-text {
  color: #333;
  line-height: 1.5;
  margin-bottom: 10px;
}
.comment-actions .el-button--text {
  color: #A67C52;
  font-size: 13px;
}
.comment-actions .el-button--text:hover {
  color: #8B5E3C;
}

/* 回复输入框 */
.reply-input {
  margin-top: 12px;
  padding-left: 20px;
}
.reply-input :deep(.el-textarea__inner) {
  border-radius: 20px;
  border: 1px solid rgba(166, 124, 82, 0.3);
  background-color: rgba(255, 255, 255, 0.8);
}
.reply-actions {
  margin-top: 8px;
  text-align: right;
}
.reply-actions .el-button--primary {
  background-color: #A67C52;
  border-color: #A67C52;
  border-radius: 30px;
}
.reply-actions .el-button--primary:hover {
  background-color: #8B5E3C;
}

/* 回复列表 */
.replies {
  margin-top: 16px;
  padding-left: 24px;
  border-left: 2px solid rgba(166, 124, 82, 0.2);
}
.reply-item {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.reply-avatar {
  flex-shrink: 0;
}
.reply-content {
  flex: 1;
}
.reply-meta {
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}
.reply-author {
  font-weight: 600;
  font-size: 13px;
  color: #333;
}
.reply-time {
  font-size: 11px;
  color: #8B5E3C;
}
.reply-text {
  font-size: 13px;
  color: #333;
  line-height: 1.5;
}

/* 作者卡片 */
.author-info {
  text-align: center;
  padding: 10px 0;
}
.author-info h3 {
  margin: 12px 0 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.author-info .el-avatar {
  border: 2px solid rgba(166, 124, 82, 0.3);
}
.follow-btn {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin: 16px 0 8px;
}
.follow-btn .el-button--primary {
  background-color: #A67C52;
  border-color: #A67C52;
  border-radius: 30px;
  font-weight: 500;
}
.follow-btn .el-button--primary.is-plain {
  background-color: transparent;
  color: #A67C52;
}
.follow-btn .el-button--primary.is-plain:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}
.follow-btn .el-button--danger.is-plain {
  border-radius: 30px;
  font-weight: 500;
}
.follow-btn .el-button--info.is-plain {
  border-radius: 30px;
  border-color: #A67C52;
  color: #A67C52;
}
.follow-btn .el-button--info.is-plain:hover {
  background-color: rgba(166, 124, 82, 0.1);
  color: #8B5E3C;
}

/* 相关文章卡片 */
.related-list {
  padding: 0;
}
.related-item {
  padding: 12px 0;
  border-bottom: 1px dashed rgba(166, 124, 82, 0.2);
  cursor: pointer;
  transition: padding-left 0.2s;
}
.related-item:last-child {
  border-bottom: none;
}
.related-link {
  color: #333;
  font-size: 14px;
  display: block;
  transition: color 0.2s;
}
.related-item:hover .related-link {
  color: #A67C52;
  padding-left: 6px;
}
.related-empty {
  text-align: center;
  color: #8B5E3C;
  padding: 20px 0;
}

/* 空状态 */
.el-empty__description {
  color: #8B5E3C;
}

/* 响应式 */
@media (max-width: 768px) {
  .edit-container {
    padding: 12px;
  }
  .article-title {
    font-size: 22px;
  }
  .cover-container {
    height: 180px;
    border-radius: 20px;
  }
  .meta-bar {
    gap: 12px;
    font-size: 12px;
  }
  .article-body {
    font-size: 15px;
  }
  .header-card :deep(.el-card__body),
  .content-card :deep(.el-card__body),
  .attachment-card :deep(.el-card__body),
  .comment-card :deep(.el-card__body),
  .author-card :deep(.el-card__body),
  .related-card :deep(.el-card__body) {
    padding: 16px;
  }
  .comment-item {
    gap: 10px;
  }
  .comment-avatar .el-avatar {
    width: 28px;
    height: 28px;
  }
  .reply-input {
    padding-left: 12px;
  }
  .replies {
    padding-left: 16px;
  }
  .follow-btn {
    flex-wrap: wrap;
    gap: 8px;
  }
  .author-info .el-avatar {
    width: 60px;
    height: 60px;
  }
}
</style>