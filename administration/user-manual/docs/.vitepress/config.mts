// User manual of the administration, deployed to GitHub Pages (see docs/user-manual.md)
// The chapters are generated from the e2e tests tagged with @doc (npm run test:e2e:docs)
import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'
import { DefaultTheme, defineConfig } from 'vitepress'

const docsDir = fileURLToPath(new URL('..', import.meta.url))

type Project = {
  directory: string
  title: string
  // Chapters shown before the others, which are sorted by file name
  leadingChapters?: string[]
}

const projects: Project[] = [
  { directory: 'bayern', title: 'Bayern – Ehrenamtskarte' },
  { directory: 'nuernberg', title: 'Nürnberg – Nürnberg-Pass', leadingChapters: ['login'] },
  { directory: 'koblenz', title: 'Koblenz – KoblenzPass' },
]

const chapterTitle = (file: string): string => {
  const heading = fs.readFileSync(file, 'utf8').match(/^# (.+)$/m)
  if (heading === null) {
    throw new Error(`The user manual chapter ${file} has no heading.`)
  }
  return heading[1]
}

const projectSidebar = ({
  directory,
  title,
  leadingChapters = [],
}: Project): DefaultTheme.SidebarItem => {
  const projectDir = path.join(docsDir, directory)
  const chapters = fs.existsSync(projectDir)
    ? fs
        .readdirSync(projectDir)
        .filter(file => file.endsWith('.md'))
        .map(file => path.basename(file, '.md'))
        .sort((a, b) => {
          const rank = (chapter: string) =>
            leadingChapters.includes(chapter)
              ? leadingChapters.indexOf(chapter)
              : leadingChapters.length
          return rank(a) - rank(b) || a.localeCompare(b)
        })
    : []
  // Fail the build instead of silently publishing a user manual without the chapters of a project
  if (chapters.length === 0) {
    throw new Error(`No user manual chapters were generated for ${directory}.`)
  }
  return {
    text: title,
    items: chapters.map(chapter => ({
      text: chapterTitle(path.join(projectDir, `${chapter}.md`)),
      link: `/${directory}/${chapter}`,
    })),
  }
}

const unknownProjects = fs
  .readdirSync(docsDir, { withFileTypes: true })
  .filter(entry => entry.isDirectory() && !entry.name.startsWith('.'))
  .map(entry => entry.name)
  .filter(name => !projects.some(project => project.directory === name))
if (unknownProjects.length > 0) {
  throw new Error(
    `Add the user manual chapters of ${unknownProjects.join(', ')} to the projects in ${import.meta.url}.`,
  )
}

export default defineConfig({
  title: 'Digitale Berechtigungskarte – Benutzerhandbuch',
  lang: 'de-DE',
  base: '/entitlementcard/',
  themeConfig: {
    // The full title is too long for the navigation bar and would cover the search
    siteTitle: 'Benutzerhandbuch',
    sidebar: projects.map(projectSidebar),
    search: { provider: 'local' },
    socialLinks: [{ icon: 'github', link: 'https://github.com/digitalfabrik/entitlementcard' }],
    outline: { label: 'Auf dieser Seite' },
    docFooter: { prev: 'Vorherige Seite', next: 'Nächste Seite' },
    darkModeSwitchLabel: 'Darstellung',
    lightModeSwitchTitle: 'Zum hellen Modus wechseln',
    darkModeSwitchTitle: 'Zum dunklen Modus wechseln',
    sidebarMenuLabel: 'Menü',
    returnToTopLabel: 'Zurück nach oben',
  },
})
