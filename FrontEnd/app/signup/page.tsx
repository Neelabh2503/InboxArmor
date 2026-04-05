import { PhoneFrame } from "@/components/phone-frame"
import { SignUpForm } from "@/components/sign-up-form"

export const metadata = {
  title: "Sign Up - Inbox Armor",
  description: "Create your Inbox Armor account to start protecting your email.",
}

export default function SignUpPage() {
  return (
    <PhoneFrame>
      <SignUpForm />
    </PhoneFrame>
  )
}
