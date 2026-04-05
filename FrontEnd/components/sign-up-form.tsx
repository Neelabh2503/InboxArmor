"use client"

import { useState, useCallback } from "react"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { ArrowLeft, ArrowRight, Shield, User, Mail, Lock, Check, X } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { PasswordInput } from "@/components/password-input"
import { PasswordStrengthBar } from "@/components/password-strength"
import {
  validateName,
  validateEmail,
  validatePassword,
  getPasswordStrength,
} from "@/lib/validation"

// import {registerUser} from "@/ApiServices/authAPI"
import { registerUser, sendVerificationLink } from "@/ApiServices/authAPI"

import { cn } from "@/lib/utils"

interface FieldErrors {
  name?: string
  email?: string
  password?: string
}

const PASSWORD_RULES = [
  { label: "6-50 characters", test: (p: string) => p.length >= 6 && p.length <= 50 },
  { label: "One uppercase letter", test: (p: string) => /[A-Z]/.test(p) },
  { label: "One lowercase letter", test: (p: string) => /[a-z]/.test(p) },
  { label: "One number", test: (p: string) => /[0-9]/.test(p) },
  { label: "One special character", test: (p: string) => /[^a-zA-Z0-9]/.test(p) },
]

export function SignUpForm() {
  const router = useRouter()
  const [name, setName] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [errors, setErrors] = useState<FieldErrors>({})
  const [touched, setTouched] = useState<Record<string, boolean>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)

  const strength = getPasswordStrength(password)

  const validateField = useCallback(
    (field: string, value: string) => {
      let result
      switch (field) {
        case "name":
          result = validateName(value)
          break
        case "email":
          result = validateEmail(value)
          break
        case "password":
          result = validatePassword(value)
          break
        default:
          return
      }
      setErrors((prev) => ({
        ...prev,
        [field]: result.valid ? undefined : result.message,
      }))
    },
    []
  )

  const handleBlur = (field: string, value: string) => {
    setTouched((prev) => ({ ...prev, [field]: true }))
    validateField(field, value)
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    const nameResult = validateName(name)
    const emailResult = validateEmail(email)
    const passwordResult = validatePassword(password)

    const newErrors: FieldErrors = {}
    if (!nameResult.valid) newErrors.name = nameResult.message
    if (!emailResult.valid) newErrors.email = emailResult.message
    if (!passwordResult.valid) newErrors.password = passwordResult.message

    setErrors(newErrors)
    setTouched({ name: true, email: true, password: true })

    if (Object.keys(newErrors).length > 0) 
      return

    // setIsSubmitting(true)
    // // Simulate API call
    // await new Promise((resolve) => setTimeout(resolve, 1500))
    // setIsSubmitting(false)
    // router.push("/home")


    try
    {
      console.log("Trying SIgnUp")
      setIsSubmitting(true)

      await registerUser(name,email,password);
      await sendVerificationLink(email);
      console.log("Sent verification link")
      router.push("/signin")
    }
    catch(error)
    {
      console.log(error);
      setErrors({email:"Email already Registered"});
    }
    finally
    {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="flex flex-1 flex-col overflow-hidden">
      {/* Header */}
      <div className="flex items-center gap-3 px-5 pb-2 pt-4">
        <Button
          variant="ghost"
          size="icon"
          asChild
          className="h-10 w-10 rounded-full"
        >
          <Link href="/" aria-label="Go back">
            <ArrowLeft className="h-5 w-5" />
          </Link>
        </Button>
      </div>

      {/* Scrollable content */}
      <div className="flex-1 overflow-y-auto">
        <div className="px-7 pb-8 pt-2 sm:px-10">
          {/* Icon + Title */}
          <div className="mb-8 flex flex-col items-center text-center">
            <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-accent/10 ring-1 ring-accent/20">
              <Shield className="h-7 w-7 text-accent" strokeWidth={2.2} />
            </div>
            <h1 className="font-mono text-2xl font-bold tracking-tight text-foreground">
              Create your account
            </h1>
            <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
              Join Inbox Armor and protect your email today
            </p>
          </div>

          {/* Form */}
          <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
            {/* Name */}
            <div className="flex flex-col gap-2">
              <Label htmlFor="name" className="text-foreground">
                <User className="h-4 w-4 text-muted-foreground" />
                Full Name
              </Label>
              <Input
                id="name"
                type="text"
                placeholder="John Doe"
                maxLength={50}
                value={name}
                onChange={(e) => {
                  setName(e.target.value)
                  if (touched.name) validateField("name", e.target.value)
                }}
                onBlur={() => handleBlur("name", name)}
                aria-invalid={touched.name && !!errors.name}
                className={cn(
                  "h-12 rounded-xl border-border bg-card text-base",
                  touched.name && errors.name && "border-destructive"
                )}
              />
              <div className="flex items-center justify-between">
                {touched.name && errors.name ? (
                  <p className="text-xs text-destructive">{errors.name}</p>
                ) : (
                  <span />
                )}
                <span className="text-xs text-muted-foreground">
                  {name.length}/50
                </span>
              </div>
            </div>

            {/* Email */}
            <div className="flex flex-col gap-2">
              <Label htmlFor="email" className="text-foreground">
                <Mail className="h-4 w-4 text-muted-foreground" />
                Email Address
              </Label>
              <Input
                id="email"
                type="email"
                placeholder="you@example.com"
                value={email}
                onChange={(e) => {
                  setEmail(e.target.value)
                  if (touched.email) validateField("email", e.target.value)
                }}
                onBlur={() => handleBlur("email", email)}
                aria-invalid={touched.email && !!errors.email}
                className={cn(
                  "h-12 rounded-xl border-border bg-card text-base",
                  touched.email && errors.email && "border-destructive"
                )}
              />
              {touched.email && errors.email && (
                <p className="text-xs text-destructive">{errors.email}</p>
              )}
            </div>

            {/* Password */}
            <div className="flex flex-col gap-2">
              <Label htmlFor="password" className="text-foreground">
                <Lock className="h-4 w-4 text-muted-foreground" />
                Password
              </Label>
              <PasswordInput
                id="password"
                placeholder="Create a strong password"
                maxLength={50}
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value)
                  if (touched.password) validateField("password", e.target.value)
                }}
                onBlur={() => handleBlur("password", password)}
                error={touched.password && !!errors.password}
              />
              {touched.password && errors.password && (
                <p className="text-xs text-destructive">{errors.password}</p>
              )}

              {/* Strength bar */}
              <PasswordStrengthBar strength={strength} visible={password.length > 0} />

              {/* Password rules checklist */}
              {password.length > 0 && (
                <div className="mt-1 flex flex-col gap-1">
                  {PASSWORD_RULES.map((rule) => {
                    const passed = rule.test(password)
                    return (
                      <div
                        key={rule.label}
                        className="flex items-center gap-2 text-xs"
                      >
                        {passed ? (
                          <Check className="h-3.5 w-3.5 text-accent" />
                        ) : (
                          <X className="h-3.5 w-3.5 text-muted-foreground/50" />
                        )}
                        <span
                          className={cn(
                            "transition-colors",
                            passed ? "text-foreground" : "text-muted-foreground"
                          )}
                        >
                          {rule.label}
                        </span>
                      </div>
                    )
                  })}
                </div>
              )}
            </div>

            {/* Submit */}
            <Button
              type="submit"
              disabled={isSubmitting}
              className="group mt-2 h-14 w-full rounded-full bg-primary text-primary-foreground text-base font-semibold shadow-md transition-all duration-200 hover:shadow-lg hover:scale-[1.02] active:scale-[0.98] disabled:opacity-70"
              size="lg"
            >
              {isSubmitting ? (
                <span className="flex items-center gap-2">
                  <span className="h-5 w-5 animate-spin rounded-full border-2 border-primary-foreground border-t-transparent" />
                  Creating account...
                </span>
              ) : (
                <>
                  Create Account
                  <ArrowRight className="ml-2 h-4 w-4 opacity-50 transition-transform group-hover:translate-x-0.5" />
                </>
              )}
            </Button>
          </form>

          {/* Login link */}
          <p className="mt-8 text-center text-sm text-muted-foreground">
            {"Already have an account? "}
            <Link
              href="/signin"
              className="font-semibold text-foreground underline underline-offset-4 transition-colors hover:text-accent"
            >
              Log In
            </Link>
          </p>

          {/* Terms */}
          <p className="mt-4 text-center text-xs leading-relaxed text-muted-foreground/70">
            {"By creating an account, you agree to our "}
            <button className="underline underline-offset-2 hover:text-muted-foreground">
              Terms of Service
            </button>
            {" and "}
            <button className="underline underline-offset-2 hover:text-muted-foreground">
              Privacy Policy
            </button>
          </p>
        </div>
      </div>
    </div>
  )
}
