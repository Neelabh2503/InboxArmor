import { HeroSection } from "@/components/sign-in/hero-section"
import { AuthButtons } from "@/components/sign-in/auth-buttons"
import { PhoneFrame } from "@/components/phone-frame"

export default function LandingPage() {
  return (
    <PhoneFrame>
      <HeroSection />
      <AuthButtons />
    </PhoneFrame>
  )
}
