"use client"

import type { ReactNode } from "react"

export function PhoneFrame({ children }: { children: ReactNode }) {
  return (
    <main className="flex min-h-dvh items-center justify-center bg-muted p-0 dark:bg-[oklch(0.08_0.005_260)] sm:p-4">
      <div
        className={
          "flex w-full flex-col overflow-hidden bg-background shadow-2xl ring-1 ring-border " +
          /* Mobile: full-screen, no rounding */
          "h-dvh max-w-none rounded-none " +
          /* sm+: phone-sized centered container */
          "sm:h-[min(100dvh-2rem,900px)] sm:max-w-[430px] sm:rounded-[2.5rem]"
        }
      >
        {children}
      </div>
    </main>
  )
}
