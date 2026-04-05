export interface ValidationResult {
  valid: boolean
  message: string
}

// Name: max 50 chars, no special characters (letters, spaces, hyphens, apostrophes allowed)
export function validateName(name: string): ValidationResult {
  if (!name.trim()) {
    return { valid: false, message: "Name is required" }
  }
  if (name.length > 50) {
    return { valid: false, message: "Name must be 50 characters or less" }
  }
  if (!/^[a-zA-Z\s'-]+$/.test(name)) {
    return { valid: false, message: "Name must contain only letters, spaces, hyphens, or apostrophes" }
  }
  return { valid: true, message: "" }
}

// Email: standard email validation
export function validateEmail(email: string): ValidationResult {
  if (!email.trim()) {
    return { valid: false, message: "Email is required" }
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(email)) {
    return { valid: false, message: "Please enter a valid email address" }
  }
  return { valid: true, message: "" }
}

// Password: 6-50 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char
export function validatePassword(password: string): ValidationResult {
  if (!password) {
    return { valid: false, message: "Password is required" }
  }
  if (password.length < 6) {
    return { valid: false, message: "Password must be at least 6 characters" }
  }
  if (password.length > 50) {
    return { valid: false, message: "Password must be 50 characters or less" }
  }
  if (!/[A-Z]/.test(password)) {
    return { valid: false, message: "Password must contain at least one uppercase letter" }
  }
  if (!/[a-z]/.test(password)) {
    return { valid: false, message: "Password must contain at least one lowercase letter" }
  }
  if (!/[0-9]/.test(password)) {
    return { valid: false, message: "Password must contain at least one number" }
  }
  if (!/[^a-zA-Z0-9]/.test(password)) {
    return { valid: false, message: "Password must contain at least one special character" }
  }
  return { valid: true, message: "" }
}

export interface PasswordStrength {
  score: number // 0-5
  label: string
  color: string
}

export function getPasswordStrength(password: string): PasswordStrength {
  let score = 0
  if (password.length >= 6) score++
  if (/[A-Z]/.test(password)) score++
  if (/[a-z]/.test(password)) score++
  if (/[0-9]/.test(password)) score++
  if (/[^a-zA-Z0-9]/.test(password)) score++

  if (score <= 1) return { score, label: "Weak", color: "bg-destructive" }
  if (score <= 2) return { score, label: "Fair", color: "bg-chart-5" }
  if (score <= 3) return { score, label: "Good", color: "bg-chart-4" }
  if (score <= 4) return { score, label: "Strong", color: "bg-accent" }
  return { score, label: "Excellent", color: "bg-accent" }
}
