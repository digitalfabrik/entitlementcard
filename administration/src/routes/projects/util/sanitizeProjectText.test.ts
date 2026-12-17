import { describe, expect, it } from 'vitest'

import sanitizeProjectText from './sanitizeProjectText'

describe('sanitizeProjectText', () => {
  it('should keep allowed tags and attributes', () => {
    const html =
      '<h2>Titel</h2><p>Text mit <strong>fett</strong>, <em>kursiv</em> und <a href="https://example.com" target="_blank" rel="noopener">Link</a></p><ul><li>Punkt</li></ul>'
    expect(sanitizeProjectText(html)).toBe(html)
  })

  it('should remove scripts and event handlers', () => {
    expect(sanitizeProjectText('<p onclick="alert(1)">Text</p><script>alert(1)</script>')).toBe(
      '<p>Text</p>',
    )
  })

  it('should remove javascript urls', () => {
    expect(sanitizeProjectText('<a href="javascript:alert(1)">Link</a>')).toBe('<a>Link</a>')
  })

  it('should remove disallowed tags but keep their text', () => {
    expect(sanitizeProjectText('<div><span style="color: red">Text</span></div>')).toBe('Text')
  })

  it('should keep plain text and trim whitespace', () => {
    expect(sanitizeProjectText('  Hof-Pass-Verwaltung  ')).toBe('Hof-Pass-Verwaltung')
  })
})
