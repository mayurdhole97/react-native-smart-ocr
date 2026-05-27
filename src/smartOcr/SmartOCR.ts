import SmartOcrNative from './NativeSmartOcr';
import type { SmartOCRScanOptions, SmartOCRScanResult } from './types';

export const SmartOCR = {
  async scanImage(
    pathOrOptions: string | SmartOCRScanOptions
  ): Promise<SmartOCRScanResult> {
    if (typeof pathOrOptions === 'string') {
      return await SmartOcrNative.scanImage(pathOrOptions);
    }

    if (typeof SmartOcrNative.scanImageWithOptions === 'function') {
      return await SmartOcrNative.scanImageWithOptions(pathOrOptions);
    }

    return await SmartOcrNative.scanImage(pathOrOptions.path);
  },

  scanImageWithOptions(options: SmartOCRScanOptions) {
    return SmartOCR.scanImage(options);
  },
};

export default SmartOCR;
