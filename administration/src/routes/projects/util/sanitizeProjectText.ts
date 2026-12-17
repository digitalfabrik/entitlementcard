import DOMPurify from 'dompurify'

const ALLOWED_TAGS = [
  'p',
  'br',
  'strong',
  'b',
  'em',
  'i',
  'u',
  'ul',
  'ol',
  'li',
  'a',
  'h2',
  'h3',
  'h4',
]
const ALLOWED_ATTR = ['href', 'target', 'rel']

// TODO 3282 Additionally sanitize the texts in the backend
const sanitizeProjectText = (html: string): string =>
  DOMPurify.sanitize(html, { ALLOWED_TAGS, ALLOWED_ATTR }).trim()

export default sanitizeProjectText
