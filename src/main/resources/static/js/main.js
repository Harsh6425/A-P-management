/**
 * AMS - Attendance Management System JavaScript
 * Handles check-in/out, toasts, and interactive features
 */

document.addEventListener('DOMContentLoaded', function() {
    // Date picker navigation
    const datePicker = document.getElementById('datePicker');
    const goButton = document.getElementById('go-button');
    
    if (datePicker && goButton) {
        goButton.addEventListener('click', function() {
            const selectedDate = datePicker.value;
            if (selectedDate) {
                window.location.href = '/attendance?date=' + selectedDate;
            }
        });
        
        // Also navigate on Enter key
        datePicker.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                goButton.click();
            }
        });
    }

    // Check-in buttons
    document.querySelectorAll('.check-in-btn').forEach(button => {
        button.addEventListener('click', function() {
            const employeeId = this.getAttribute('data-id');
            performAttendanceAction('/api/attendance/check-in', employeeId, 'Check-in');
        });
    });

    // Check-out buttons
    document.querySelectorAll('.check-out-btn').forEach(button => {
        button.addEventListener('click', function() {
            const employeeId = this.getAttribute('data-id');
            performAttendanceAction('/api/attendance/check-out', employeeId, 'Check-out');
        });
    });
});

/**
 * Perform check-in or check-out action
 */
function performAttendanceAction(url, employeeId, actionName) {
    fetch(url, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({ employeeId: parseInt(employeeId) })
    })
    .then(response => {
        if (!response.ok) {
            return response.text().then(text => {
                throw new Error(text || `${actionName} failed`);
            });
        }
        return response.json();
    })
    .then(data => {
        showToast(`${actionName} successful!`, 'success');
        // Reload page after short delay to show updated status
        setTimeout(() => window.location.reload(), 1000);
    })
    .catch(error => {
        console.error('Error:', error);
        showToast(error.message || `${actionName} failed. Please try again.`, 'error');
    });
}

/**
 * Show toast notification
 */
function showToast(message, type = 'info') {
    const toastEl = document.getElementById('toast');
    if (!toastEl) {
        // Fallback to alert if toast element doesn't exist
        alert(message);
        return;
    }
    
    const toastTitle = document.getElementById('toast-title');
    const toastBody = document.getElementById('toast-body');
    
    // Set colors based on type
    toastEl.classList.remove('bg-success', 'bg-danger', 'bg-warning', 'text-white');
    
    switch(type) {
        case 'success':
            toastTitle.textContent = 'Success';
            toastEl.classList.add('bg-success', 'text-white');
            break;
        case 'error':
            toastTitle.textContent = 'Error';
            toastEl.classList.add('bg-danger', 'text-white');
            break;
        case 'warning':
            toastTitle.textContent = 'Warning';
            toastEl.classList.add('bg-warning');
            break;
        default:
            toastTitle.textContent = 'Info';
    }
    
    toastBody.textContent = message;
    
    const toast = new bootstrap.Toast(toastEl, {
        autohide: true,
        delay: 3000
    });
    toast.show();
}

/**
 * Confirm deletion
 */
function confirmDelete(message) {
    return confirm(message || 'Are you sure you want to delete this item?');
}

/**
 * Format date for display
 */
function formatDate(dateString) {
    const options = { year: 'numeric', month: 'short', day: 'numeric' };
    return new Date(dateString).toLocaleDateString('en-US', options);
}

/**
 * Format time for display
 */
function formatTime(dateTimeString) {
    const options = { hour: 'numeric', minute: '2-digit', hour12: true };
    return new Date(dateTimeString).toLocaleTimeString('en-US', options);
}