const OPAQUE_ALPHA = 0xff000000
const UINT32_RANGE = 2 ** 32

// Converts '#RRGGBB' to an opaque ARGB color as signed 32-bit integer (GraphQL Int), e.g. '#D88C51' to -2585519.
// Opaque colors always exceed the signed range, so they are shifted into the negative range.
const hexToArgb = (hexColor: string): number =>
  OPAQUE_ALPHA + parseInt(hexColor.slice(1), 16) - UINT32_RANGE

export default hexToArgb
