---
name: Bug report
about: Broken checksums, bad docs, or repo problems (not app bugs — upstream is archived)
title: "[BUG] "
labels: bug
assignees: ''
---

## Description
<!-- A clear description of the problem. -->

## Checklist
- [ ] This is about the **repository/artifact**, not app usage (for app usage, see docs/faq.md)
- [ ] I read the [FAQ](../docs/faq.md)

## For APK integrity issues
Paste the output of:
```bash
cd releases && sha256sum -c SHA256SUMS
```
Expected: `d57a4c36d8efb24ba51f4ec4d6459097061dea93a383fef02a2dd89368573752  StrykerOSS-6.0.apk: OK`

## For documentation issues
File and section:

What's wrong / what should it say:

## Additional context
<!-- Links, screenshots, etc. -->
