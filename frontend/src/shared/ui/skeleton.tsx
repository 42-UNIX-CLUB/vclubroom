import { cn } from "cn"

function Skeleton({ className, ...props }: React.ComponentProps<"div">) {
  return (
    <div
      data-slot="skeleton"
      className={cn("animate-pulse rounded-sm bg-muted [background-image:repeating-conic-gradient(var(--dither)_0_25%,transparent_0_50%)] [background-size:4px_4px] [animation-timing-function:steps(4,end)]", className)}
      {...props}
    />
  )
}

export { Skeleton }
