#!/usr/bin/env bash
# Claude Code UserPromptSubmit hook: appends every prompt verbatim to docs/ai-log/issue-<n>.md.
# The issue number is read from the branch name (issue-<n>-...). Never blocks the prompt.
set -u
input=$(cat)
root=$(git rev-parse --show-toplevel 2>/dev/null) || exit 0
branch=$(git -C "$root" rev-parse --abbrev-ref HEAD 2>/dev/null || echo "")
if [[ "$branch" =~ ^issue-([0-9]+) ]]; then name="issue-${BASH_REMATCH[1]}"; num="${BASH_REMATCH[1]}"; else name="general"; num=""; fi
dir="$root/docs/ai-log"; file="$dir/$name.md"
mkdir -p "$dir"

if command -v jq >/dev/null 2>&1; then
  prompt=$(printf '%s' "$input" | jq -r '.prompt // empty')
else
  # On Windows, "python3" can be a Microsoft Store stub that exists but fails, so run each candidate.
  py=""
  for candidate in python3 python "py -3"; do
    if $candidate -c 'import sys; sys.exit(sys.version_info[0] != 3)' >/dev/null 2>&1; then py=$candidate; break; fi
  done
  [ -z "$py" ] && exit 0
  # Read and write raw bytes as UTF-8: Windows Python otherwise uses the system code page.
  prompt=$(printf '%s' "$input" | $py -c 'import json,sys; sys.stdout.buffer.write(json.loads(sys.stdin.buffer.read().decode("utf-8")).get("prompt","").encode("utf-8"))')
fi
[ -z "$prompt" ] && exit 0

if [ ! -f "$file" ]; then
  if [ -f "$dir/TEMPLATE.md" ]; then
    # "|" as the delimiter: branch names such as claude/xyz contain "/".
    sed -e "s/<number>/${num:-general}/g" -e "s|<short-name>|${branch#issue-$num-}|g" "$dir/TEMPLATE.md" > "$file"
  else
    printf '# %s\n\n## AI prompts\n\n## What I must be able to explain in the demo\n' "$name" > "$file"
  fi
fi

count=$(grep -c '^### Prompt ' "$file" 2>/dev/null || true)
n=$(( ${count:-0} + 1 ))
author=$(git -C "$root" config user.name 2>/dev/null || echo "unknown")
stamp=$(date '+%Y-%m-%d %H:%M')
quoted=$(printf '%s\n' "$prompt" | sed 's/^/> /')
block=$(printf '### Prompt %s\n\n- **Tool:** Claude Code\n- **By:** %s\n- **Time:** %s\n\n%s\n\n**Result:** _pending_\n' "$n" "$author" "$stamp" "$quoted")

# Insert before the next section so prompts stay in their own section.
marker='## Match report'
grep -qF "$marker" "$file" || marker='## What I must be able to explain in the demo'
if grep -qF "$marker" "$file"; then
  tmp=$(mktemp)
  BLOCK="$block" awk -v m="$marker" 'index($0,m)==1 && !done {print ENVIRON["BLOCK"]; print ""; done=1} {print}' "$file" > "$tmp" && mv "$tmp" "$file"
else
  printf '\n%s\n' "$block" >> "$file"
fi
exit 0
