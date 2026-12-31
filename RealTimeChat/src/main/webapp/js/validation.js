/**
 * Client-side validation for login/register forms.
 * NOTE: This is a UX convenience only. The server (Java servlets) always
 * re-validates every field independently and never trusts these results.
 */

const EMAIL_REGEX = /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/;
const PASSWORD_REGEX = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=!]).{8,}$/;

function showFieldError(inputEl, errorEl, message) {
    inputEl.classList.add('is-invalid');
    if (errorEl) errorEl.textContent = message;
}

function clearFieldError(inputEl) {
    inputEl.classList.remove('is-invalid');
}

function attachLoginValidation() {
    const form = document.getElementById('loginForm');
    if (!form) return;

    form.addEventListener('submit', function (e) {
        let valid = true;
        const email = document.getElementById('email');
        const password = document.getElementById('password');

        clearFieldError(email);
        clearFieldError(password);

        if (!EMAIL_REGEX.test(email.value.trim())) {
            showFieldError(email, document.getElementById('emailError'), 'Please enter a valid email address.');
            valid = false;
        }
        if (password.value.trim().length === 0) {
            showFieldError(password, document.getElementById('passwordError'), 'Password is required.');
            valid = false;
        }
        if (!valid) e.preventDefault();
    });
}

function attachRegisterValidation() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    form.addEventListener('submit', function (e) {
        let valid = true;
        const fullName = document.getElementById('fullName');
        const email = document.getElementById('email');
        const password = document.getElementById('password');
        const confirmPassword = document.getElementById('confirmPassword');

        [fullName, email, password, confirmPassword].forEach(clearFieldError);

        if (fullName.value.trim().length === 0) {
            showFieldError(fullName, document.getElementById('fullNameError'), 'Full name is required.');
            valid = false;
        }
        if (!EMAIL_REGEX.test(email.value.trim())) {
            showFieldError(email, document.getElementById('emailError'), 'Please enter a valid email address.');
            valid = false;
        }
        if (!PASSWORD_REGEX.test(password.value)) {
            showFieldError(password, document.getElementById('passwordError'),
                'Password must be 8+ chars with uppercase, lowercase, digit & special character.');
            valid = false;
        }
        if (password.value !== confirmPassword.value) {
            showFieldError(confirmPassword, document.getElementById('confirmPasswordError'), 'Passwords do not match.');
            valid = false;
        }
        if (!valid) e.preventDefault();
    });
}
