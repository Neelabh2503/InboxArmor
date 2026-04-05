"use client"

import { useState, useCallback, useRef, useEffect } from "react"
import {
  Search,
  MailOpen,
  ChevronDown,
  Loader2,
} from "lucide-react"

import { getEmailMetaData } from "@/ApiServices/emailAPI"

import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { cn } from "@/lib/utils"
import { EmailCard } from "@/components/inbox/email-card"
import { EmailDetailView } from "@/components/inbox/email-detail"
import type { EmailMeta } from "@/lib/constants"
import { AVATAR_COLORS } from "@/lib/constants"
import { fetchFullEmail } from "@/ApiServices/emailAPI"

const PAGE_SIZE = 5

interface InboxListProps {
  onOpenProfile?: () => void
  currentEmail?: string
}

function mapBackendEmail(email: any, index: number): EmailMeta {

  const nameMatch = email.fromAddress.match(/^(.*?)</)

  const senderName = nameMatch
    ? nameMatch[1].trim()
    : email.fromAddress.split("@")[0]

  return {
    id: email.gmailId,
    senderName,
    senderEmail: email.fromAddress,
    subject: email.subject,
    preview: email.snippet,
    timestamp: new Date(email.date).toLocaleString(),
    isRead: email.isRead,
    isStarred: email.isStarred,
    confidenceScore: email.confidenceScore ?? null,
    category:
      email.confidenceScore == null
        ? "safe"
        : email.confidenceScore > 80
          ? "safe"
          : email.confidenceScore > 40
            ? "suspicious"
            : email.confidenceScore > 10
              ? "phishing"
              : "spam",
    avatarColor: AVATAR_COLORS[index % AVATAR_COLORS.length],
  };
}

export function InboxList({ onOpenProfile, currentEmail }: InboxListProps) {

  const [emails, setEmails] = useState<EmailMeta[]>([])
  const [page, setPage] = useState(1)
  const [isLoading, setIsLoading] = useState(false)
  const [hasMore, setHasMore] = useState(true)
  const [searchQuery, setSearchQuery] = useState("")
  const [filter, setFilter] = useState<string>("all")
  const [selectedEmail, setSelectedEmail] = useState<EmailMeta | null>(null)
  const [selectedAccount, setSelectedAccount] = useState<string | null>(null)
  const [emailDetail, setEmailDetail] = useState<any | null>(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const scrollRef = useRef<HTMLDivElement>(null)

  const fetchEmails = async (pg: number) => {
    try {

      setIsLoading(true)

      const data = await getEmailMetaData(pg, PAGE_SIZE, selectedAccount!)

      const mapped = data.content.map((e: any, i: number) =>
        mapBackendEmail(e, emails.length + i)
      )

      if (pg === 1) {
        setEmails(mapped)
      } else {
        setEmails(prev => [...prev, ...mapped])
      }

      if (data.last) setHasMore(false)

      setPage(pg)

    } catch (err) {
      console.error(err)
    } finally {
      setIsLoading(false)
    }
  }

  useEffect(() => {

    const account = localStorage.getItem("currentSelectedAccount")

    if (account) {
      setSelectedAccount(account)
    }

  }, [])

  useEffect(() => {

    if (!selectedAccount) return

    setEmails([])
    setPage(1)
    setHasMore(true)

    fetchEmails(1)

  }, [selectedAccount])

  const openEmail = async (email: EmailMeta) => {
    try {

      setDetailLoading(true)

      const data = await fetchFullEmail(email.id)

      setEmailDetail({
        ...email,
        preview: data.body,
        reasoning: data.reasoning,
        suggestions: data.suggestions,
        verdict: data.verdict,
        confidenceScore: data.confidenceScore,
      })

    } catch (err) {

      console.error(err)
      alert("Unable to open email")

    } finally {

      setDetailLoading(false)

    }
  }

  useEffect(() => {

    const handleStorageChange = () => {

      const account = localStorage.getItem("currentSelectedAccount")

      setSelectedAccount(account)
    }

    window.addEventListener("storage", handleStorageChange)

    return () => window.removeEventListener("storage", handleStorageChange)

  }, [])

  const loadMore = useCallback(async () => {

    if (isLoading || !hasMore) return

    const nextPage = page + 1

    fetchEmails(nextPage)

  }, [isLoading, hasMore, page])

  const toggleStar = useCallback((id: string) => {

    setEmails(prev =>
      prev.map(e =>
        e.id === id ? { ...e, isStarred: !e.isStarred } : e
      )
    )

  }, [])

  const filteredEmails = emails.filter((e) => {

    const matchesSearch =
      !searchQuery ||
      e.senderName.toLowerCase().includes(searchQuery.toLowerCase()) ||
      e.subject.toLowerCase().includes(searchQuery.toLowerCase())

    const matchesFilter =
      filter === "all" || e.category === filter

    return matchesSearch && matchesFilter

  })

  const FILTERS = [
    { key: "all", label: "All" },
    { key: "safe", label: "Safe" },
    { key: "suspicious", label: "Suspicious" },
    { key: "phishing", label: "Phishing" },
    { key: "spam", label: "Spam" },
  ]


  if (emailDetail) {
    return (
      <EmailDetailView
        email={emailDetail}
        onBack={() => setEmailDetail(null)}
      />
    )
  }

  return (

    <div className="flex flex-1 flex-col overflow-hidden">

      <header className="bg-card/95 px-5 pb-2 pt-3 backdrop-blur-md border-b border-border shadow-[0_1px_3px_rgba(0,0,0,0.15)]">

        <div className="mb-3 flex items-center justify-between">

          <div className="flex items-center gap-2.5">

            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-accent/10 ring-1 ring-accent/20">
              <MailOpen className="h-5 w-5 text-accent" strokeWidth={2.2} />
            </div>

            <div>
              <h1 className="font-mono text-base font-bold tracking-tight text-foreground">
                Inbox
              </h1>
              <p className="text-[11px] text-muted-foreground">
                {filteredEmails.length} messages
              </p>
            </div>

          </div>

          <button
            onClick={onOpenProfile}
            className="relative flex h-10 w-10 items-center justify-center overflow-hidden rounded-full bg-accent ring-2 ring-accent/30 transition-all hover:ring-accent/60"
          >
            <span className="text-sm font-bold text-accent-foreground">
              {selectedAccount ? selectedAccount.charAt(0).toUpperCase() : "A"}
            </span>
          </button>

        </div>

        {selectedAccount && (

          <div className="mb-2 flex items-center gap-2 rounded-lg bg-accent/5 px-3 py-1.5 ring-1 ring-accent/10">

            <div className="h-2 w-2 rounded-full bg-accent" />

            <span className="truncate text-[11px] font-medium text-muted-foreground">
              {selectedAccount}
            </span>

          </div>

        )}

        <div className="relative mb-3">

          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />

          <Input
            placeholder="Search emails..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="h-10 rounded-xl border-border bg-secondary/50 pl-9 text-sm"
          />

        </div>

        <div className="flex gap-2 overflow-x-auto pb-1 no-scrollbar">

          {FILTERS.map((f) => (

            <button
              key={f.key}
              onClick={() => setFilter(f.key)}
              className={cn(
                "shrink-0 rounded-full px-3 py-1.5 text-[11px] font-semibold transition-all duration-200",
                filter === f.key
                  ? "bg-accent text-accent-foreground shadow-sm"
                  : "bg-secondary text-muted-foreground hover:bg-secondary/80"
              )}
            >
              {f.label}
            </button>

          ))}

        </div>

      </header>

      <div ref={scrollRef} className="flex-1 overflow-y-auto px-4 pt-3 pb-2 no-scrollbar">

        <div className="flex flex-col gap-2.5">

          {filteredEmails.map((email, index) => (

            <EmailCard
              key={email.id}
              email={email}
              onToggleStar={toggleStar}
              onSelect={openEmail}
              animationDelay={Math.min(index * 60, 400)}
            />

          ))}

        </div>

        {hasMore && (

          <div className="flex justify-center py-4">

            <Button
              variant="ghost"
              size="sm"
              onClick={loadMore}
              disabled={isLoading}
              className="h-9 gap-2 rounded-full text-xs font-semibold text-muted-foreground"
            >

              {isLoading ? (

                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  Loading...
                </>

              ) : (

                <>
                  Load more
                  <ChevronDown className="h-3.5 w-3.5" />
                </>

              )}

            </Button>

          </div>

        )}

        {!hasMore && (

          <p className="py-4 text-center text-[11px] text-muted-foreground">
            {"You've reached the end"}
          </p>

        )}

      </div>

    </div>
  )
}