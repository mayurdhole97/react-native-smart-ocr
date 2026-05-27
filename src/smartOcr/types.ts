export type SmartOCRCornerPoint = { x: number; y: number };

export type SmartOCRBoundingBox = {
  left: number;
  top: number;
  right: number;
  bottom: number;
};

export type SmartOCRElement = {
  text: string;
  boundingBox: SmartOCRBoundingBox | null;
  cornerPoints: SmartOCRCornerPoint[];
};

export type SmartOCRLine = {
  text: string;
  boundingBox: SmartOCRBoundingBox | null;
  cornerPoints: SmartOCRCornerPoint[];
  elements: SmartOCRElement[];
};

export type SmartOCRBlock = {
  text: string;
  boundingBox: SmartOCRBoundingBox | null;
  cornerPoints: SmartOCRCornerPoint[];
  lines: SmartOCRLine[];
};

export type SmartOCRPreprocessOptions = {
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

export type SmartOCRScanOptions = {
  path: string;
  enhance?: boolean;
  preprocess?: SmartOCRPreprocessOptions;
};

export type SmartOCRScanResult = {
  text: string;
  confidence: number;
  processingTime: number;
  blocks: SmartOCRBlock[];
};
