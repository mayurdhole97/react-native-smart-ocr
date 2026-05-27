#import "SmartOcr.h"

@implementation SmartOcr
RCT_EXPORT_MODULE(SmartOCR)

RCT_EXPORT_METHOD(scanImage:(id)options
                  resolver:(RCTPromiseResolveBlock)resolve
                  rejecter:(RCTPromiseRejectBlock)reject)
{
  NSString *path = nil;
  if ([options isKindOfClass:[NSString class]]) {
    path = (NSString *)options;
  } else if ([options isKindOfClass:[NSDictionary class]]) {
    path = ((NSDictionary *)options)[@"path"];
  }
  if (path == nil || ![path isKindOfClass:[NSString class]] || path.length == 0) {
    reject(@"SMART_OCR_INVALID_PATH", @"Expected 'path' to be a non-empty string", nil);
    return;
  }

  resolve(@{
    @"text": @"iOS OCR not implemented yet",
    @"confidence": @(0),
    @"processingTime": @(0),
    @"blocks": @[],
  });
}

@end
