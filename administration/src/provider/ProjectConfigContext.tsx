import { ReactElement, ReactNode, createContext } from 'react'

import type { ProjectConfig } from '../project-configs'
import { config as defaultConfig } from '../project-configs/bayern/config'

export const ProjectConfigContext = createContext<ProjectConfig>(defaultConfig)

export const ProjectConfigProvider = ({
  children,
  projectConfig,
}: {
  children: ReactNode
  projectConfig: ProjectConfig
}): ReactElement => (
  <ProjectConfigContext.Provider value={projectConfig}>{children}</ProjectConfigContext.Provider>
)
