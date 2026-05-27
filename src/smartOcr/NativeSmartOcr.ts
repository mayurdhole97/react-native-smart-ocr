import { NativeModules } from 'react-native';
export type NativeSmartOCRPreprocessOptions = {
  resize?: {
    enabled?: boolean;
    maxDimension?: number;
  };
  grayscale?: {
    enabled?: boolean;
  };
  denoise?: {
    enabled?: boolean;
    method?: 'gaussian' | 'median';
    kernelSize?: number;
  };
  contrast?: {
    enabled?: boolean;
    clipLimit?: number;
    tileGridSize?: number;
  };
  adaptiveThreshold?: {
    enabled?: boolean;
    method?: 'mean' | 'gaussian';
    blockSize?: number;
    c?: number;
  };
  sharpen?: {
    enabled?: boolean;
    amount?: number;
  };
  deskew?: {
    enabled?: boolean;
    maxAngle?: number;
  };
};

export type NativeSmartOCRScanOptions = {
  path: string;
  enhance?: boolean;
  preprocess?: NativeSmartOCRPreprocessOptions;
};

export type NativeSmartOCRCornerPoint = { x: number; y: number };

export type NativeSmartOCRBoundingBox = {
  left: number;
  top: number;
  right: number;
  bottom: number;
};

export type NativeSmartOCRElement = {
  text: string;
  boundingBox: NativeSmartOCRBoundingBox | null;
  cornerPoints: NativeSmartOCRCornerPoint[];
};

export type NativeSmartOCRLine = {
  text: string;
  boundingBox: NativeSmartOCRBoundingBox | null;
  cornerPoints: NativeSmartOCRCornerPoint[];
  elements: NativeSmartOCRElement[];
};

export type NativeSmartOCRBlock = {
  text: string;
  boundingBox: NativeSmartOCRBoundingBox | null;
  cornerPoints: NativeSmartOCRCornerPoint[];
  lines: NativeSmartOCRLine[];
};

export type NativeSmartOCRScanResult = {
  text: string;
  confidence: number;
  processingTime: number;
  blocks: NativeSmartOCRBlock[];
};

export type NativeSmartOCRModule = {
  scanImage(path: string): Promise<NativeSmartOCRScanResult>;
  scanImageWithOptions?(
    options: NativeSmartOCRScanOptions
  ): Promise<NativeSmartOCRScanResult>;
};

const SmartOcrNative = NativeModules.SmartOCR;

export default SmartOcrNative;
