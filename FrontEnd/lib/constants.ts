// Category config for email classifications
export const CATEGORY_CONFIG = {
  safe: { label: "Spam", color: "#8b5cf6", bg: "bg-[#8b5cf6]/10" },
  suspicious: { label: "Phishing", color: "#ef4444", bg: "bg-[#ef4444]/10" },
  phishing: { label: "Suspicious", color: "#f59e0b", bg: "bg-[#f59e0b]/10" },
  spam: { label: "Safe", color: "#22c55e", bg: "bg-[#22c55e]/10" },
} as const

export type EmailCategory = keyof typeof CATEGORY_CONFIG

// Avatar color palette
export const AVATAR_COLORS = [
  "#3b82f6",
  "#22c55e",
  "#ef4444",
  "#f59e0b",
  "#8b5cf6",
  "#ec4899",
  "#06b6d4",
  "#f97316",
] as const

// Linked email accounts
export interface LinkedEmail {
  email: string
  name: string
  avatarColor: string
  unreadCount: number
}

export const LINKED_EMAILS: LinkedEmail[] = [
  { email: "alex.morgan@gmail.com", name: "Alex Morgan", avatarColor: "#3b82f6", unreadCount: 3 },
  { email: "alex.morgan@outlook.com", name: "Alex Morgan", avatarColor: "#06b6d4", unreadCount: 0 },
  { email: "alex.work@company.io", name: "Alex Morgan (Work)", avatarColor: "#22c55e", unreadCount: 12 },
  { email: "a.morgan.dev@proton.me", name: "Alex M.", avatarColor: "#8b5cf6", unreadCount: 1 },
]

// Email metadata type
export interface EmailMeta {
  id: string
  senderName: string
  senderEmail: string
  subject: string
  preview: string
  timestamp: string
  isRead: boolean
  isStarred: boolean
  confidenceScore: number
  category: EmailCategory
  avatarColor: string
}

// Verdict config for email detail view
export const VERDICT_CONFIG = {
  safe: {
    label: "Legitimate",
    color: "#22c55e",
    bg: "bg-[#22c55e]/10",
    border: "border-[#22c55e]/20",
  },
  suspicious: {
    label: "Suspicious",
    color: "#f59e0b",
    bg: "bg-[#f59e0b]/10",
    border: "border-[#f59e0b]/20",
  },
  phishing: {
    label: "Phishing Detected",
    color: "#ef4444",
    bg: "bg-[#ef4444]/10",
    border: "border-[#ef4444]/20",
  },
  spam: {
    label: "Spam",
    color: "#8b5cf6",
    bg: "bg-[#8b5cf6]/10",
    border: "border-[#8b5cf6]/20",
  },
} as const

export const REASONING_MAP: Record<EmailCategory, string> = {
  safe: "The email appears to be from a legitimate, verified sender. Domain authentication (SPF, DKIM, DMARC) checks have all passed. No suspicious URLs or attachments were detected in the forensic scan. The content does not contain any phishing indicators or malicious payload signatures.",
  suspicious: "The sender domain does not fully match the claimed organization. While SPF checks passed, DKIM alignment is partial. The email contains external links that redirect through an unfamiliar intermediary domain. Content analysis detected moderate urgency language patterns commonly associated with social engineering attempts.",
  phishing: "Multiple red flags detected: The sender domain is a known impersonation of a legitimate service. The email contains deceptive links disguised to look like official URLs but redirect to a credential harvesting page. Content analysis revealed classic phishing patterns including urgency, threat of account suspension, and requests for sensitive information.",
  spam: "The email originates from a domain with extremely low reputation scores and is flagged across multiple threat intelligence databases. Content analysis reveals classic spam patterns: unrealistic financial promises, excessive use of urgency markers, and links to known malicious domains.",
}

export const SUGGESTION_MAP: Record<EmailCategory, string> = {
  safe: "This appears to be a genuine message. No action is required unless you want to verify the sender independently. The message is safe to interact with.",
  suspicious: "Exercise caution with this email. Avoid clicking any links before independently verifying the sender. If the email claims to be from a known organization, navigate to their website directly rather than using provided links.",
  phishing: "DO NOT click any links or download attachments from this email. If you have already interacted with it, change your passwords immediately and enable 2FA. Report this email to your IT security team.",
  spam: "This email is almost certainly fraudulent. Do not engage with the sender, click any links, or reply. It has been automatically moved to quarantine. We recommend blocking the sender domain entirely.",
}
