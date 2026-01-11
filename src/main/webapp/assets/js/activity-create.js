document.addEventListener('DOMContentLoaded', function() {
    initForm();
});

function initForm() {
    const form = document.getElementById('activityForm');
    form.addEventListener('submit', handleSubmit);

    // 设置最小时间为当前时间
    const now = new Date();
    const minDateTime = now.toISOString().slice(0, 16);
    document.getElementById('startTime').min = minDateTime;
    document.getElementById('endTime').min = minDateTime;

    // 开始时间变化时，更新结束时间的最小值
    document.getElementById('startTime').addEventListener('change', function() {
        document.getElementById('endTime').min = this.value;
    });
}

async function handleSubmit(e) {
    e.preventDefault();

    const formData = new FormData(e.target);
    const data = {
        title: formData.get('title'),
        description: formData.get('description'),
        location: formData.get('location'),
        startTime: formData.get('startTime').replace('T', ' ') + ':00',
        endTime: formData.get('endTime').replace('T', ' ') + ':00',
        maxParticipants: parseInt(formData.get('maxParticipants'))
    };

    // 验证时间
    if (new Date(data.startTime) >= new Date(data.endTime)) {
        showToast('结束时间必须晚于开始时间', 'error');
        return;
    }

    // 处理图片上传
    const coverImageFile = document.getElementById('coverImage').files[0];
    if (coverImageFile) {
        try {
            const imageUrl = await uploadImage(coverImageFile);
            data.coverImage = imageUrl;
        } catch (error) {
            showToast('图片上传失败', 'error');
            return;
        }
    }

    // 提交表单
    try {
        const response = await fetch('/smart-community/api/activity/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token')
            },
            body: JSON.stringify(data)
        });

        const result = await response.json();

        if (result.code === 200) {
            showToast('活动发布成功', 'success');
            setTimeout(() => {
                location.href = 'list.html';
            }, 1000);
        } else {
            showToast(result.message || '发布失败', 'error');
        }
    } catch (error) {
        console.error('发布活动失败:', error);
        showToast('网络错误，请稍后重试', 'error');
    }
}

async function uploadImage(file) {
    const formData = new FormData();
    formData.append('file', file);

    const response = await fetch('/smart-community/api/upload', {
        method: 'POST',
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        },
        body: formData
    });

    const result = await response.json();
    if (result.code === 200) {
        return result.data.urls[0];
    } else {
        throw new Error(result.message || '上传失败');
    }
}

function showToast(message, type) {
    alert(message);
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '../../index.html';
}
