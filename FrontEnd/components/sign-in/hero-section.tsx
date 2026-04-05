"use client"

import Image from "next/image"
import { Shield } from "lucide-react"

export function HeroSection() {
  return (
    <div className="relative w-full flex-1 min-h-0 overflow-hidden rounded-b-[2.5rem]">
      {/* Hero Image */}
      <Image
        src="/images/inbox-armor-hero.jpg"
        alt="Inbox Armor - Email Security"
        fill
        className="object-cover"
        priority
      />

      {/* Overlay gradient */}
      <div className="absolute inset-0 bg-gradient-to-b from-foreground/20 via-foreground/10 to-background" />

      {/* Content overlay */}
      <div className="absolute bottom-0 left-0 right-0 flex flex-col items-center px-6 pb-10">
        {/* Shield icon badge */}
        <div className="mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-card shadow-lg ring-1 ring-border">
          <Shield className="h-7 w-7 text-accent" strokeWidth={2.2} />
        </div>

        {/* Title */}
        <h1 className="font-mono text-3xl font-bold tracking-tight text-foreground sm:text-4xl text-balance text-center">
          Inbox Armor
        </h1>

        {/* Subtitle */}
        <p className="mt-2 max-w-[260px] text-center text-sm leading-relaxed text-muted-foreground">
          Intelligent protection for your email. Stay safe, stay productive.
        </p>
      </div>
    </div>
  )
}
