"use client"

import { useState, useCallback } from "react"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { ArrowLeft, ArrowRight, Shield, Mail, Lock } from "lucide-react"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { PasswordInput } from "@/components/password-input"
import { validateEmail } from "@/lib/validation"
import { cn } from "@/lib/utils"
import { logIn } from "@/ApiServices/authAPI"
import { forgotPassword } from "@/ApiServices/authAPI"

interface FieldErrors {
  email?: string
  password?: string
}

export function SignInForm() {
  const router = useRouter()
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [errors, setErrors] = useState<FieldErrors>({})
  const [touched, setTouched] = useState<Record<string, boolean>>({})
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [showVerify, setShowVerify] = useState(false)
  const [verifyEmail, setVerifyEmail] = useState("")
  const [verifyMessage, setVerifyMessage] = useState("")
  const [showForgot, setShowForgot] = useState(false)
  const [forgotEmail, setForgotEmail] = useState(email)
  const [forgotMessage, setForgotMessage] = useState("")
  const [forgotLoading, setForgotLoading] = useState(false)


  // async function handleForgotPassword() {
  //   try {
  //     setForgotLoading(true)
  //     setForgotMessage("Sending reset link...")

  //     await forgotPassword(forgotEmail)

  //     setForgotMessage("Password reset link sent to your email")
  //   } catch (err) {
  //     setForgotMessage("Email not registered")
  //   } finally {
  //     setForgotLoading(false)
  //   }
  // }

  async function handleForgotPassword() {
    if (!forgotEmail) {
      setForgotMessage("Please enter your email")
      return
    }

    const result = validateEmail(forgotEmail)
    if (!result.valid) {
      setForgotMessage(result.message)
      return
    }

    try {
      setForgotLoading(true)
      setForgotMessage("Sending reset link...")

      await forgotPassword(forgotEmail)

      setForgotMessage("Password reset link sent to your email")
    } catch (err) {
      setForgotMessage("Email not registered")
    } finally {
      setForgotLoading(false)
    }
  }

  async function handleSendVerification() {
    try {
      setVerifyMessage("Sending...")

      const res = await fetch(
        process.env.NEXT_PUBLIC_BACKEND_URI + "/auth/verifyEmail",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            email: verifyEmail,
          }),
        }
      )

      if (!res.ok)
        throw new Error()
      setVerifyMessage("Verification email sent")
    }
    catch {
      setVerifyMessage("Failed to send verification email")
    }
  }

  const validateField = useCallback((field: string, value: string) => {
    if (field === "email") {
      const result = validateEmail(value)
      setErrors((prev) => ({
        ...prev,
        email: result.valid ? undefined : result.message,
      }))
    }
    else if (field === "password") {
      setErrors((prev) => ({
        ...prev,
        password: value ? undefined : "Password is required",
      }))
    }
  },
    []
  )

  const handleBlur = (field: string, value: string) => {
    setTouched((prev) => ({ ...prev, [field]: true }))
    validateField(field, value)
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    console.log("SUbmit button hit!!!!")
    const emailResult = validateEmail(email)
    const newErrors: FieldErrors = {}
    if (!emailResult.valid) newErrors.email = emailResult.message
    if (!password) newErrors.password = "Password is required"

    setErrors(newErrors)
    setTouched({ email: true, password: true })

    if (Object.keys(newErrors).length > 0) return

    // setIsSubmitting(true)
    // // Simulate API call
    // await new Promise((resolve) => setTimeout(resolve, 1500))
    // setIsSubmitting(false)
    // router.push("/home")

    try {
      setIsSubmitting(true)
      await logIn(email, password);
      router.push("/home")
    }
    catch (error) {
      console.error(error)
      setErrors({ email: "Invalid email or Password or Email Verification Pending", })
    }
    finally {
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
              Welcome back
            </h1>
            <p className="mt-2 text-sm leading-relaxed text-muted-foreground">
              Sign in to your Inbox Armor account
            </p>
          </div>

          {/* Form */}
          <form onSubmit={handleSubmit} className="flex flex-col gap-5" noValidate>
            {/* Email */}
            <div className="flex flex-col gap-2">
              <Label htmlFor="signin-email" className="text-foreground">
                <Mail className="h-4 w-4 text-muted-foreground" />
                Email Address
              </Label>
              <Input
                id="signin-email"
                type="email"
                placeholder="you@example.com"
                value={email}
                // onChange={(e) => {
                //   setEmail(e.target.value)
                //   if (touched.email) validateField("email", e.target.value)
                // }}
                onChange={(e) => {
                  setEmail(e.target.value)
                  setForgotEmail(e.target.value)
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
              <div className="flex items-center justify-between">
                <Label htmlFor="signin-password" className="text-foreground">
                  <Lock className="h-4 w-4 text-muted-foreground" />
                  Password
                </Label>
                <button
                  type="button"
                  onClick={() => setShowForgot(!showForgot)}
                  className="text-xs font-medium text-accent transition-colors hover:text-accent/80"
                >
                  Forgot password?
                </button>
              </div>
              <PasswordInput
                id="signin-password"
                placeholder="Enter your password"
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
            </div>
            {showForgot && (
              <div className="flex flex-col gap-2 mt-2">
                <Input
                  type="email"
                  placeholder="Enter your email To send Reset password"
                  value={forgotEmail}
                  onChange={(e) => setForgotEmail(e.target.value)}
                  className="h-10"
                />

                <Button
                  size="sm"
                  onClick={handleForgotPassword}
                  disabled={forgotLoading}
                  className="rounded-full"
                >
                  {forgotLoading ? "Sending..." : "Send Reset Link"}
                </Button>

                {forgotMessage && (
                  <p className="text-xs text-muted-foreground">{forgotMessage}</p>
                )}
              </div>
            )}
            {/* Submit */}
            <Button
              type="submit"
              disabled={isSubmitting}
              className="group mt-2 h-14 w-full rounded-full bg-primary text-primary-foreground text-base font-semibold shadow-md transition-all duration-200 hover:shadow-lg hover:scale-[1.02] active:scale-[0.98] disabled:opacity-70"
              size="lg"
            >
              {/* <button type="submit"className="w-full bg-blue-500 text-white"> */}
              {isSubmitting ? (
                <span className="flex items-center gap-2">
                  <span className="h-5 w-5 animate-spin rounded-full border-2 border-primary-foreground border-t-transparent" />
                  Signing in...
                </span>
              ) : (
                <>
                  Sign In
                  <ArrowRight className="ml-2 h-4 w-4 opacity-50 transition-transform group-hover:translate-x-0.5" />
                </>
              )}
              {/* </button> */}
            </Button>
          </form>

          {/* Divider */}
          {/* <div className="my-6 flex w-full items-center gap-4">
            <div className="h-px flex-1 bg-border" />
            <span className="text-xs font-medium uppercase tracking-widest text-muted-foreground">
              or continue with
            </span>
            <div className="h-px flex-1 bg-border" />
          </div> */}

          {/* Social buttons */}
          <div className="flex w-full gap-3">
            {/* <Button
              variant="outline"
              className="h-14 flex-1 rounded-full border-border bg-card text-base font-semibold text-foreground transition-all duration-200 hover:bg-secondary hover:shadow-md hover:scale-[1.02] active:scale-[0.98]"
              size="lg"
            >
              <GoogleIcon className="mr-2.5 h-5 w-5" />
              Google
            </Button> */}

            {/* <Button
              variant="outline"
              className="h-14 flex-1 rounded-full border-border bg-card text-base font-semibold text-foreground transition-all duration-200 hover:bg-secondary hover:shadow-md hover:scale-[1.02] active:scale-[0.98]"
              size="lg"
            >
              <AppleIcon className="mr-2.5 h-5 w-5" />
              Apple
            </Button> */}
          </div>

          {/* Sign up link */}
          <p className="mt-8 text-center text-sm text-muted-foreground">
            {"Don't have an account? "}
            <Link
              href="/signup"
              className="font-semibold text-foreground underline underline-offset-4 transition-colors hover:text-accent"
            >
              Sign Up
            </Link>
          </p>
          <div className="mt-3 flex justify-center">
            <button
              type="button"
              onClick={() => setShowVerify(!showVerify)}
              className="text-xs text-accent underline hover:text-accent/80"
            >
              Didn't receive verification email?
            </button>
          </div>
        </div>
        {showVerify && (
          <div className="mt-3 flex flex-col gap-2 items-center">
            <Input
              type="email"
              placeholder="Enter your email"
              value={verifyEmail}
              onChange={(e) => setVerifyEmail(e.target.value)}
              className="h-10 w-64"
            />

            <Button
              size="sm"
              onClick={handleSendVerification}
              className="rounded-full"
            >
              Send Verification Link
            </Button>

            {verifyMessage && (
              <p className="text-xs text-muted-foreground">{verifyMessage}</p>
            )}
          </div>
        )}
      </div>

    </div>
  )
}
