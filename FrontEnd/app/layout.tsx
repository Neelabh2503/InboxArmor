import type { Metadata } from 'next'
import { DM_Sans, Space_Grotesk } from 'next/font/google'
import { ThemeProvider } from '@/components/theme-provider'
import './globals.css'
import RegisterSW from "./register-sw"

const dmSans = DM_Sans({ subsets: ["latin"], variable: "--font-dm-sans" });
const spaceGrotesk = Space_Grotesk({ subsets: ["latin"], variable: "--font-space-grotesk" });

// export const metadata: Metadata = {
//   title: 'Inbox Armor - Secure Your Email',
//   description:
//     'Protect your inbox with intelligent email security powered by Inbox Armor.',
// };

export const metadata: Metadata = {
  title: 'Inbox Armor - Secure Your Email',
  description: 'Protect your inbox with intelligent email security powered by Inbox Armor.',
  manifest: "/manifest.json"
};


export default function RootLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {

  return (
    <html lang="en" suppressHydrationWarning>
      <body className={`${dmSans.variable} ${spaceGrotesk.variable} font-sans antialiased`}>
        
        <RegisterSW />

        <ThemeProvider
          attribute="class"
          defaultTheme="light"
          enableSystem
          disableTransitionOnChange
        >
          {children}
        </ThemeProvider>

      </body>
    </html>
  )
}