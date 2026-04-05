import { PhoneFrame } from "@/components/phone-frame"
import { SignInForm } from "@/components/sign-in-form"

export const metadata = {
  title: "Sign In - Inbox Armor",
  description: "Sign in to your Inbox Armor account.",
}

export default function SignInPage() {
  return (
    <PhoneFrame>
      <SignInForm />
    </PhoneFrame>
  )
}
