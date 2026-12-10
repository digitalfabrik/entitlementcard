import { describe, expect, it } from 'vitest'

import hexToArgb from './hexToArgb'

describe('hexToArgb', () => {
  it.each([
    ['#D88C51', -2585519],
    ['#f9b787', -411769],
    ['#000000', -16777216],
    ['#FFFFFF', -1],
  ])('should convert %s to the opaque signed ARGB value %i', (hexColor, argb) => {
    expect(hexToArgb(hexColor)).toBe(argb)
  })
})
