
"use client"

import { useState } from "react"
import {
  ShieldCheck,
  ShieldAlert,
  ShieldX,
  AlertTriangle,
  Lightbulb,
  Brain,
  Clock,
  MoreHorizontal,
} from "lucide-react"

import { cn } from "@/lib/utils"
import { ScreenHeader } from "@/components/widgets/screen-header"
import { AvatarCircle } from "@/components/widgets/avatar-circle"
import { ConfidenceBadge } from "@/components/widgets/confidence-indicator"

import type { EmailMeta } from "@/lib/constants"
import { VERDICT_CONFIG } from "@/lib/constants"

const VERDICT_ICONS = {
  safe: ShieldCheck,
  suspicious: ShieldAlert,
  phishing: ShieldX,
  spam: AlertTriangle,
}

interface EmailDetailViewProps {
  email: EmailMeta & {
    reasoning?: string
    suggestions?: string
    verdict?: string
  }
  onBack: () => void
}

export function EmailDetailView({ email, onBack }: EmailDetailViewProps) {

  const [starred, setStarred] = useState(email.isStarred)

  const verdictKey =
    email.verdict === "legitimate"
      ? "safe"
      : email.verdict === "phishing"
      ? "phishing"
      : email.verdict === "suspicious"
      ? "suspicious"
      : "spam"

  const verdict = VERDICT_CONFIG[verdictKey]

  const VerdictIcon = VERDICT_ICONS[verdictKey]

  return (
    <div className="flex flex-1 flex-col overflow-hidden">

      <ScreenHeader
        title={email.subject}
        onBack={onBack}
        trailing={
          <div className="flex items-center gap-1">

            <button
              onClick={() => setStarred(!starred)}
              className="p-2"
              aria-label={starred ? "Unstar" : "Star"}
            >
              {/* <Star
                className={cn(
                  "h-5 w-5 transition-all duration-200",
                  starred ? "fill-[#f59e0b] text-[#f59e0b]" : "text-muted-foreground"
                )}
              /> */}
            </button>

            {/* <button className="p-2" aria-label="More options">
              <MoreHorizontal className="h-5 w-5 text-muted-foreground" />
            </button> */}

          </div>
        }
      />

      <div className="flex-1 overflow-y-auto px-5 pb-4 no-scrollbar">

        {/* Sender info */}
        <div className="mt-4 flex items-start gap-3">

          <AvatarCircle
            name={email.senderName}
            color={email.avatarColor}
            size="lg"
          />

          <div className="min-w-0 flex-1">

            <div className="flex items-center justify-between gap-2">

              <div className="min-w-0">

                <p className="truncate text-sm font-bold text-foreground">
                  {email.senderName}
                </p>

                <p className="truncate text-xs text-muted-foreground">
                  {email.senderEmail}
                </p>

              </div>

              <ConfidenceBadge score={email.confidenceScore} />

            </div>

            <div className="mt-1 flex items-center gap-1.5 text-[11px] text-muted-foreground">

              <Clock className="h-3 w-3" />

              <span>{email.timestamp}</span>

            </div>

          </div>

        </div>

        {/* Verdict */}
        <div
          className={cn(
            "mt-4 flex items-center gap-2.5 rounded-xl border px-4 py-3",
            verdict.bg,
            verdict.border
          )}
        >

          <VerdictIcon
            className="h-5 w-5 shrink-0"
            style={{ color: verdict.color }}
            strokeWidth={2.2}
          />

          <span
            className="text-sm font-semibold"
            style={{ color: verdict.color }}
          >
            {"Verdict: "}
            {verdict.label}
          </span>

        </div>

        {/* Email Body */}
        <div className="mt-5">

          <p className="text-sm leading-relaxed text-foreground">

            {email.preview}

          </p>

        </div>

        <div className="my-5 h-px bg-border" />

        {/* Reasoning */}
        <div className="rounded-2xl bg-secondary/50 p-4 ring-1 ring-border">

          <div className="mb-3 flex items-center gap-2.5">

            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#ec4899]/10">

              <Brain className="h-4 w-4 text-[#ec4899]" strokeWidth={2.2} />

            </div>

            <h3 className="font-mono text-sm font-bold text-foreground">
              Reasoning
            </h3>

          </div>

          <p className="text-xs leading-relaxed text-muted-foreground">

            {email.reasoning}

          </p>

        </div>

        {/* Suggestion */}
        <div className="mt-3 rounded-2xl bg-secondary/50 p-4 ring-1 ring-border">

          <div className="mb-3 flex items-center gap-2.5">

            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#f59e0b]/10">

              <Lightbulb className="h-4 w-4 text-[#f59e0b]" strokeWidth={2.2} />

            </div>

            <h3 className="font-mono text-sm font-bold text-foreground">
              Suggestion
            </h3>

          </div>

          <p className="text-xs leading-relaxed text-muted-foreground">

            {email.suggestions}

          </p>

        </div>

      </div>

    </div>
  )
}