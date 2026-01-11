document.addEventListener('DOMContentLoaded', function() {
    loadActivityDetail();
});

async function loadActivityDetail() {
    const urlParams = new URLSearchParams(window.location.search);
    const activityId = urlParams.get('id');

    if (!activityId) {
        showError('缺少活动ID');
        return;
    }

    try {
        const response = await fetch(`/smart-community/api/activity/detail?id=${activityId}`, {
            headers: {
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            }
        });

        const result = await response.json();

        if (result.code === 200) {
            displayActivityDetail(result.data);
        } else {
            showError(result.message || '加载失败');
        }
    } catch (error) {
        console.error('加载活动详情失败:', error);
        showError('网络错误，请稍后重试');
    }
}

function displayActivityDetail(activity) {
    const container = document.getElementById('activityDetail');
    const statusMap = {
        'upcoming': { text: '即将开始', class: 'bg-primary-subtle text-primary' },
        'ongoing': { text: '进行中', class: 'bg-success-subtle text-success' },
        'completed': { text: '已结束', class: 'bg-secondary-subtle text-secondary' },
        'cancelled': { text: '已取消', class: 'bg-danger-subtle text-danger' }
    };
    const status = statusMap[activity.status] || { text: activity.status, class: '' };

    container.innerHTML = `
        <div class="card-body">
            ${activity.coverImage ? `
                <div class="detail-cover">
                    <img src="${activity.coverImage}" alt="${activity.title}">
                </div>
            ` : ''}
            
            <div class="d-flex justify-content-between align-items-start mb-4">
                <h2 class="mb-0">${escapeHtml(activity.title)}</h2>
                <span class="status-badge ${status.class}">${status.text}</span>
            </div>

            <div class="row mb-4">
                <div class="col-md-6">
                    <div class="info-item">
                        <i class="ri-time-line"></i>
                        <div>
                            <div class="text-muted small">活动时间</div>
                            <div class="fw-medium">${formatDateTime(activity.startTime)} - ${formatDateTime(activity.endTime)}</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="info-item">
                        <i class="ri-map-pin-line"></i>
                        <div>
                            <div class="text-muted small">活动地点</div>
                            <div class="fw-medium">${escapeHtml(activity.location)}</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="info-item">
                        <i class="ri-user-line"></i>
                        <div>
                            <div class="text-muted small">组织者</div>
                            <div class="fw-medium">${escapeHtml(activity.organizerName || '未知')}</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="info-item">
                        <i class="ri-group-line"></i>
                        <div>
                            <div class="text-muted small">参与人数</div>
                            <div class="fw-medium">
                                <span class="text-primary">${activity.currentParticipants}</span> / ${activity.maxParticipants}人
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="mb-4">
                <h5 class="mb-3">活动详情</h5>
                <div class="p-3 bg-light rounded">
                    ${escapeHtml(activity.description || '暂无详情')}
                </div>
            </div>

            <div class="d-flex gap-2">
                ${createActionButtons(activity)}
                <button class="btn btn-secondary" onclick="history.back()">
                    <i class="ri-arrow-left-line me-1"></i>返回
                </button>
            </div>
        </div>
    `;
}

function createActionButtons(activity) {
    const isFull = activity.currentParticipants >= activity.maxParticipants;
    const isCompleted = activity.status === 'completed' || activity.status === 'cancelled';

    if (isCompleted) {
        return '';
    }

    if (activity.isRegistered) {
        return `<button class="btn btn-danger" onclick="cancelRegistration(${activity.id})">
            <i class="ri-close-line me-1"></i>取消报名
        </button>`;
    }

    if (isFull) {
        return '<button class="btn btn-secondary" disabled>人数已满</button>';
    }

    return `<button class="btn btn-success" onclick="registerActivity(${activity.id})">
        <i class="ri-calendar-check-line me-1"></i>立即报名
    </button>`;
}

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
            loadActivityDetail();
        } else {
            showToast(result.message || '报名失败', 'error');
        }
    } catch (error) {
        console.error('报名失败:', error);
        showToast('网络错误，请稍后重试', 'error');
    }
}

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
            loadActivityDetail();
        } else {
            showToast(result.message || '取消报名失败', 'error');
        }
    } catch (error) {
        console.error('取消报名失败:', error);
        showToast('网络错误，请稍后重试', 'error');
    }
}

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

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function showToast(message, type) {
    alert(message);
}

function showError(message) {
    const container = document.getElementById('activityDetail');
    container.innerHTML = `
        <div class="card-body text-center py-5">
            <i class="ri-error-warning-line fs-1 text-danger d-block mb-3"></i>
            <p class="text-muted">${message}</p>
            <button class="btn btn-primary mt-3" onclick="history.back()">返回</button>
        </div>
    `;
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '../../index.html';
}
