# The Tailored CV is generated as a plan and rendered by code

The tailoring agent returns a plan that references Profile ids and supplies only reworded Achievements; code renders it to Markdown, copying employers, titles and dates from the Profile. We rejected letting the model write the CV directly because it can silently alter those facts, leaving the guardrail to catch them in free text.
