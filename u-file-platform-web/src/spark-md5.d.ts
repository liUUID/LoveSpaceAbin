declare module 'spark-md5' {
  class SparkMD5ArrayBuffer {
    append(arrayBuffer: ArrayBuffer): void
    end(raw?: boolean): string
  }
  const SparkMD5: {
    ArrayBuffer: typeof SparkMD5ArrayBuffer
    hash(content: string, raw?: boolean): string
    hashBinary(content: string, raw?: boolean): string
  }
  export default SparkMD5
}
