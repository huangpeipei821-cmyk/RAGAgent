export function cleanMarkdownMarkers(text) {
  if (!text) {
    return '';
  }

  return String(text)
    .split('\n')
    .map((line) => line
      .replace(/^\s{0,3}#{1,6}\s*/g, '')
      .replace(/\*\*(.*?)\*\*/g, '$1')
      .replace(/__(.*?)__/g, '$1')
      .replace(/(^|[^*])\*([^*]+)\*(?!\*)/g, '$1$2')
      .replace(/`([^`]*)`/g, '$1')
      .replace(/^\s*[-*+]\s+/g, ''))
    .join('\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}
