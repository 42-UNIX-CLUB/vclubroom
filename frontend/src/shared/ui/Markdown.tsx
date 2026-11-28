import ReactMarkdown, { type Components } from "react-markdown";
import rehypeSanitize from "rehype-sanitize";
import remarkGfm from "remark-gfm";
import { cn } from "@/shared/lib/utils";

const linkClass = "text-primary underline underline-offset-4";

/** Only images from this site load: the CSP blocks others (07-security §7), and they could track who reads. */
function isSameSite(src: string): boolean {
  try {
    return new URL(src, window.location.href).origin === window.location.origin;
  } catch {
    return false;
  }
}

/**
 * Links in user content open in a new tab and pass no referrer or ranking (07-security §7). Images from this site are
 * sized to fit the post; others become a link to the image, named by its alt text.
 */
const components: Components = {
  a: ({ href, children }) => (
    <a href={href} target="_blank" rel="noopener noreferrer nofollow" className={linkClass}>
      {children}
    </a>
  ),
  img: ({ src, alt }) => {
    if (typeof src !== "string" || !src) return null;
    if (isSameSite(src)) {
      return <img src={src} alt={alt ?? ""} loading="lazy" className="inline-block h-auto max-h-[28rem] max-w-full rounded-lg" />;
    }
    return (
      <a href={src} target="_blank" rel="noopener noreferrer nofollow" className={linkClass}>
        {alt || src}
      </a>
    );
  },
};

/**
 * Renders user-written Markdown (posts, club descriptions), with GitHub's extensions: bare links, tables, task lists
 * and strikethrough. Raw HTML is never rendered, and rehype-sanitize strips anything unsafe that Markdown itself can
 * express (e.g. javascript: links).
 */
export function Markdown({ children, className }: { children: string; className?: string }) {
  return (
    <div
      className={cn(
        "space-y-3 text-sm leading-relaxed break-words",
        "[&_ul]:list-disc [&_ul]:pl-5 [&_ol]:list-decimal [&_ol]:pl-5 [&_h1]:text-xl [&_h2]:text-lg [&_h1,&_h2,&_h3]:font-semibold",
        "[&_code]:rounded [&_code]:bg-muted [&_code]:px-1 [&_pre]:overflow-x-auto [&_pre]:rounded-lg [&_pre]:bg-muted [&_pre]:p-3",
        "[&_blockquote]:border-l-2 [&_blockquote]:pl-3 [&_blockquote]:text-muted-foreground",
        "[&_table]:block [&_table]:max-w-full [&_table]:overflow-x-auto [&_table]:border-collapse",
        "[&_th,&_td]:border [&_th,&_td]:px-2 [&_th,&_td]:py-1 [&_th]:bg-muted [&_th]:text-left [&_th]:font-medium",
        "[&_li:has(>input)]:list-none [&_ul:has(>li>input)]:pl-0 [&_li>input]:mr-1.5 [&_del]:text-muted-foreground",
        className,
      )}
    >
      <ReactMarkdown remarkPlugins={[remarkGfm]} rehypePlugins={[rehypeSanitize]} components={components}>
        {children}
      </ReactMarkdown>
    </div>
  );
}