let currentStatus = '';

// 页面加载完成后初始化
document.addEventListener('DOMContentLoaded', function() {
    initFilterTabs();
    loadActivities();
});

// 初始化筛选标签
function initFilterTabs() {
    const tabs = document.querySelectorAll('.filter-tabs .btn');
    tabs.forEach(tab => {
        tab.addEventListener('click', function() {
            tabs.forEach(t => {
                t.classList.remove('btn-primary');
                t.classList.add('btn-soft-primary');
            });
            this.classList.remove('btn-soft-primary');
            this.classList.add('btn-primary');
            currentStatus = this.dataset.status;
            loadActivities();
        });
    });
}

// 加载活动列表
async function loadActivities() {
    const listContainer = document.getElementById('activityList');
    listContainer.innerHTML = `
        <div class="col-12 text-center py-5">
            <div class="spinner-border text-primary" role="status">
                <span class="visually-hidden">加载中...</span>
            </div>
        </div>
    `;

    try {
        const url = currentStatus 
            ? `/smart-community/api/activity/list?status=${currentStatus}`
            : '/smart-community/api/activity/list';
        
        const response = await fetch(url, {
            headers: {
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            }
        });

        const result = await response.json();

        if (result.code === 200) {
            displayActivities(result.data);
        } else {
            showError(result.message || '加载失败');
        }
    } catch (error) {
        console.error('加载活动列表失败:', error);
        showError('网络错误，请稍后重试');
    }
}

// 显示活动列表
function displayActivities(activities) {
    const listContainer = document.getElementById('activityList');

    if (!activities || activities.length === 0) {
        listContainer.innerHTML = `
            <div class="col-12">
                <div class="card">
                    <div class="card-body text-center py-5">
                        <i class="ri-calendar-event-line fs-1 text-muted d-block mb-3"></i>
                        <p class="text-muted mb-0">暂无活动</p>
                    </div>
                </div>
            </div>
        `;
        return;
    }

    listContainer.innerHTML = activities.map(activity => createActivityCard(activity)).join('');
}

// 创建活动卡片
function createActivityCard(activity) {
    const statusMap = {
        'upcoming': { text: '即将开始', class: 'status-upcoming' },
        'ongoing': { text: '进行中', class: 'status-ongoing' },
        'completed': { text: '已结束', class: 'status-completed' },
        'cancelled': { text: '已取消', class: 'status-cancelled' }
    };

    const status = statusMap[activity.status] || { text: activity.status, class: '' };
    const isFull = activity.currentParticipants >= activity.maxParticipants;
    const isCompleted = activity.status === 'completed' || activity.status === 'cancelled';

    return `
        <div class="col-xl-4 col-lg-6 col-md-6">
            <div class="card activity-card" style="cursor: pointer;" onclick="viewDetail(${activity.id})">
                <div class="activity-cover">
                    ${activity.coverImage ? `<img src="${activity.coverImage}" alt="${activity.title}">` : ''}
                    <span class="activity-status ${status.class}">${status.text}</span>
                </div>
                <div class="card-body">
                    <h5 class="card-title text-truncate mb-3">${escapeHtml(activity.title)}</h5>
                    <p class="text-muted mb-3" style="height: 48px; overflow: hidden; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;">
                        ${escapeHtml(activity.description || '')}
                    </p>
                    
                    <div class="mb-3">
                        <div class="activity-info-item">
                            <i class="ri-time-line"></i>
                            <span>${formatDateTime(activity.startTime)}</span>
                        </div>
                        <div class="activity-info-item">
                            <i class="ri-map-pin-line"></i>
                            <span>${escapeHtml(activity.location)}</span>
                        </div>
                        <div class="activity-info-item">
                            <i class="ri-user-line"></i>
                            <span>${escapeHtml(activity.organizerName || '未知')}</span>
                        </div>
                    </div>

                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <span class="participants-badge">
                            <i class="ri-group-line me-1"></i>
                            <span class="participants-count">${activity.currentParticipants}</span>
                            <span>/${activity.maxParticipants}人</span>
                        </span>
                    </div>

                    <div onclick="event.stopPropagation()">
                        ${createActionButtons(activity, isFull, isCompleted)}
                    </div>
                </div>
            </div>
        </div>
    `;
}

// 创建操作按钮
function createActionButtons(activity, isFull, isCompleted) {
    if (isCompleted) {
        return '<button class="btn btn-soft-secondary btn-sm w-100" onclick="viewDetail(' + activity.id + ')">查看详情</button>';
    }

    if (activity.isRegistered) {
        return `
            <div class="d-grid gap-2">
                <button class="btn btn-registered btn-sm" disabled>
                    <i class="ri-checkbox-circle-line me-1"></i>已报名
                </button>
                <button class="btn btn-soft-danger btn-sm" onclick="cancelRegistration(${activity.id})">
                    <i class="ri-close-line me-1"></i>取消报名
                </button>
            </div>
        `;
    }

    if (isFull) {
        return '<button class="btn btn-secondary btn-sm w-100" disabled>人数已满</button>';
    }

    return `
        <button class="btn btn-success btn-sm btn-register" onclick="registerActivity(${activity.id})">
            <i class="ri-calendar-check-line me-1"></i>立即报名
        </button>
    `;
}

// 报名活动
async function registerActivity(activityId) {
    try {
        const response = await fetch('/smart-community/api/activity/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            },
            body: JSON.stringify({ activityId })
        });

        const result = await response.json();

        if (result.code === 200) {
            showToast('报名成功', 'success');
            loadActivities();
        } else {
            showToast(result.message || '报名失败', 'error');
        }
    } catch (error) {
        console.error('报名失败:', error);
        showToast('网络错误，请稍后重试', 'error');
    }
}

// 取消报名
async function cancelRegistration(activityId) {
    if (!confirm('确定要取消报名吗？')) {
        return;
    }

    try {
        const response = await fetch('/smart-community/api/activity/cancel', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            },
            body: JSON.stringify({ activityId })
        });

        const result = await response.json();

        if (result.code === 200) {
            showToast('取消报名成功', 'success');
            loadActivities();
        } else {
            showToast(result.message || '取消报名失败', 'error');
        }
    } catch (error) {
        console.error('取消报名失败:', error);
        showToast('网络错误，请稍后重试', 'error');
    }
}

// 查看详情
function viewDetail(activityId) {
    location.href = `detail.html?id=${activityId}`;
}

// 格式化日期时间
function formatDateTime(timestamp) {
    if (!timestamp) return '';
    const date = new Date(timestamp);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hour = String(date.getHours()).padStart(2, '0');
    const minute = String(date.getMinutes()).padStart(2, '0');
    return `${year}-${month}-${day} ${hour}:${minute}`;
}

// HTML转义
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// 显示提示消息
function showToast(message, type) {
    alert(message);
}

// 退出登录
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '../../index.html';
}
