const API_BASE_URL = '/smart-community/api';

// 页面加载完成后执行
document.addEventListener('DOMContentLoaded', function() {
    checkAuth();

    // 加载用户信息并更新菜单
    loadUserInfoAndMenu();

    // 初始化侧边栏切换
    initSidebarToggle();

    // 初始化工具提示
    initTooltips();
    
});

// 检查认证状态
function checkAuth() {
    const token = localStorage.getItem('token');
    const currentPage = window.location.pathname;

    // 如果在登录或注册页面，不需要检查
    if (currentPage.includes('index.html') || currentPage.includes('register.html')) {
        if (token) {
            // 已登录，跳转到首页
            window.location.href = '/smart-community/dashboard.html';
        }
        return;
    }

    // 其他页面需要登录
    if (!token) {
        // 根据当前路径判断登录页位置
        if (currentPage.includes('/pages/')) {
            window.location.href = '../../index.html';
        } else {
            window.location.href = '/smart-community/index.html';
        }
        return;
    }
    
}

// 加载用户信息并更新菜单
function loadUserInfoAndMenu() {
    const userStr = localStorage.getItem('user');
    
    if (userStr) {
        const user = JSON.parse(userStr);
        
        // 更新页面上的用户信息
        const userNameElement = document.getElementById('userName');
        const userRoleElement = document.getElementById('userRole');
        
        if (userNameElement) {
            userNameElement.textContent = user.realName || user.username;
        }
        
        if (userRoleElement) {
            const roleMap = {
                'resident': '居民',
                'property': '物业管理员',
                'service': '服务商'
            };
            userRoleElement.textContent = roleMap[user.role] || '用户';
        }

        // 根据角色显示不同的菜单
        updateMenuByRole(user.role);
    }
}

// 根据角色更新菜单
function updateMenuByRole(role) {
    const navbarNav = document.getElementById('navbar-nav');
    if (!navbarNav) {
        return;
    }

    let menuHTML = `
        <li class="menu-title"><span>菜单</span></li>
        <li class="nav-item">
            <a class="nav-link menu-link" href="${getBasePath()}dashboard.html">
                <i class="ri-dashboard-2-line"></i> <span>首页</span>
            </a>
        </li>
    `;

    if (role === 'resident') {
        // 居民菜单
        menuHTML += `
            <li class="menu-title"><i class="ri-more-fill"></i> <span>社区服务</span></li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/service/repair.html">
                    <i class="ri-tools-line"></i> <span>报修服务</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/service/property-fee.html">
                    <i class="ri-money-dollar-circle-line"></i> <span>物业缴费</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/service/parking.html">
                    <i class="ri-parking-box-line"></i> <span>停车管理</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/service/visitor.html">
                    <i class="ri-user-add-line"></i> <span>访客登记</span>
                </a>
            </li>

            <li class="menu-title"><i class="ri-more-fill"></i> <span>社区互动</span></li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/community/posts.html">
                    <i class="ri-chat-3-line"></i> <span>邻里圈</span>
                </a>
            </li>

            <li class="menu-title"><i class="ri-more-fill"></i> <span>活动中心</span></li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/activity/list.html">
                    <i class="ri-calendar-event-line"></i> <span>活动列表</span>
                </a>
            </li>
        `;
    } else if (role === 'property') {
        // 物业管理员菜单
        menuHTML += `
            <li class="menu-title"><i class="ri-more-fill"></i> <span>服务管理</span></li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/property/repair-manage.html">
                    <i class="ri-tools-line"></i> <span>报修管理</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/property/fee-manage.html">
                    <i class="ri-money-dollar-circle-line"></i> <span>费用管理</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/property/parking-manage.html">
                    <i class="ri-parking-box-line"></i> <span>停车管理</span>
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/property/visitor-manage.html">
                    <i class="ri-user-add-line"></i> <span>访客管理</span>
                </a>
            </li>
        `;
    } else if (role === 'service') {
        // 维修师傅菜单 - 不显示首页，直接从工作台开始
        menuHTML = `
            <li class="menu-title"><span>工作台</span></li>
            <li class="nav-item">
                <a class="nav-link menu-link" href="${getBasePath()}pages/service/work-orders.html">
                    <i class="ri-file-list-3-line"></i> <span>我的工单</span>
                </a>
            </li>
        `;
    }

    navbarNav.innerHTML = menuHTML;
    
    // 高亮当前页面
    highlightCurrentPage();
}

// 获取基础路径
function getBasePath() {
    const path = window.location.pathname;
    if (path.includes('/pages/')) {
        return '../../';
    }
    return '';
}

// 高亮当前页面
function highlightCurrentPage() {
    const currentPath = window.location.pathname;
    const links = document.querySelectorAll('.nav-link');
    
    links.forEach(link => {
        const href = link.getAttribute('href');
        if (href && currentPath.includes(href.replace('../../', '').replace('../', ''))) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });
}

// 初始化侧边栏切换
function initSidebarToggle() {
    const toggleBtn = document.querySelector('.vertical-menu-btn');
    const sidebar = document.querySelector('.app-menu');

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', function() {
            sidebar.classList.toggle('show');
        });

        // 点击外部关闭侧边栏
        document.addEventListener('click', function(e) {
            if (!sidebar.contains(e.target) && !toggleBtn.contains(e.target)) {
                sidebar.classList.remove('show');
            }
        });
    }
}

// 初始化工具提示
function initTooltips() {
    const tooltipTriggerList = [].slice.call(
        document.querySelectorAll('[data-bs-toggle="tooltip"]')
    );
    tooltipTriggerList.map(function(tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

// 退出登录
function logout() {
    if (confirm('确定要退出登录吗？')) {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        
        // 获取正确的登录页路径
        const currentPath = window.location.pathname;
        let loginPath = '/smart-community/index.html';
        
        // 如果在pages子目录，需要返回根目录
        if (currentPath.includes('/pages/')) {
            loginPath = '../../index.html';
        }
        
        window.location.href = loginPath;
    }
}

// API请求封装
async function apiRequest(url, options = {}) {
    const token = localStorage.getItem('token');
    
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': token ? `Bearer ${token}` : ''
        }
    };

    const mergedOptions = {
        ...defaultOptions,
        ...options,
        headers: {
            ...defaultOptions.headers,
            ...options.headers
        }
    };

    try {
        const response = await fetch(`${API_BASE_URL}${url}`, mergedOptions);
        const result = await response.json();

        // 如果返回401，说明token过期，跳转到登录页
        if (result.code === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            window.location.href = 'index.html';
            return null;
        }

        return result;
    } catch (error) {
        showToast('网络错误，请稍后重试', 'danger');
        return null;
    }
}

// 文件上传
async function uploadFile(file) {
    const token = localStorage.getItem('token');
    const formData = new FormData();
    formData.append('file', file);

    try {
        const response = await fetch(`${API_BASE_URL}/upload`, {
            method: 'POST',
            headers: {
                'Authorization': token ? `Bearer ${token}` : ''
            },
            body: formData
        });

        const result = await response.json();
        return result;
    } catch (error) {
        showToast('文件上传失败', 'danger');
        return null;
    }
}

// 图片预览
function previewImage(input, previewContainer) {
    if (input.files && input.files[0]) {
        const reader = new FileReader();
        
        reader.onload = function(e) {
            const preview = document.createElement('div');
            preview.className = 'image-preview';
            preview.innerHTML = `
                <img src="${e.target.result}" alt="预览">
                <button type="button" class="remove-image" onclick="removePreview(this)">
                    <i class="ri-close-line"></i>
                </button>
            `;
            previewContainer.appendChild(preview);
        };
        
        reader.readAsDataURL(input.files[0]);
    }
}

// 移除预览图片
function removePreview(button) {
    button.closest('.image-preview').remove();
}

// 格式化日期
function formatDate(dateString) {
    const date = new Date(dateString);
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    
    return `${year}-${month}-${day} ${hours}:${minutes}`;
}

// 显示Toast提示
function showToast(message, type = 'success') {
    let toastContainer = document.querySelector('.toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    const toastId = 'toast-' + Date.now();
    const toastHTML = `
        <div id="${toastId}" class="toast align-items-center text-white bg-${type} border-0" role="alert">
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        </div>
    `;

    toastContainer.insertAdjacentHTML('beforeend', toastHTML);

    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, { delay: 3000 });
    toast.show();

    toastElement.addEventListener('hidden.bs.toast', function() {
        toastElement.remove();
    });
}

// 显示加载状态
function showLoading(element) {
    element.disabled = true;
    element.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>加载中...';
}

// 隐藏加载状态
function hideLoading(element, text) {
    element.disabled = false;
    element.innerHTML = text;
}

// 确认对话框
function confirmAction(message, callback) {
    if (confirm(message)) {
        callback();
    }
}
