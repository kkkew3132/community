// 加载用户头像和基本信息
async function loadUserInfo() {
    try {
        const token = localStorage.getItem('token');
        if (!token) {
            console.warn('未找到token，跳过用户信息加载');
            return;
        }

        const response = await fetch('/smart-community/api/user/profile', {
            headers: {
                'Authorization': 'Bearer ' + token
            }
        });
        
        const result = await response.json();
        
        if (result.code === 200) {
            const user = result.data;
            updateUserDisplay(user);
            
            // 更新localStorage中的用户信息
            localStorage.setItem('user', JSON.stringify(user));
        } else {
            console.error('加载用户信息失败:', result.message);
        }
    } catch (error) {
        console.error('加载用户信息出错:', error);
    }
}

// 更新页面上的用户显示
function updateUserDisplay(user) {
    // 更新头像
    const avatarElements = document.querySelectorAll('.header-profile-user, #headerAvatar');
    avatarElements.forEach(el => {
        if (user.avatar) {
            el.src = user.avatar;
        }
    });
    
    // 更新用户名
    const nameElements = document.querySelectorAll('.user-name-text, #headerUserName');
    nameElements.forEach(el => {
        el.textContent = user.realName || user.username;
    });
    
    // 更新角色
    const roleElements = document.querySelectorAll('.user-name-sub-text');
    roleElements.forEach(el => {
        el.textContent = getRoleText(user.role);
    });
}

// 获取角色文本
function getRoleText(role) {
    const roleMap = {
        'resident': '居民',
        'property': '物业管理员',
        'service': '服务商'
    };
    return roleMap[role] || role;
}

// 页面加载时自动执行
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', loadUserInfo);
} else {
    loadUserInfo();
}
