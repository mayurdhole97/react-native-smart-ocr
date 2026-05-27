import { useState } from 'react';

import { SafeAreaView, Button, Text, ScrollView } from 'react-native';

import { launchImageLibrary } from 'react-native-image-picker';
import { SmartOCR } from 'react-native-smart-ocr';

export default function App() {
  const [result, setResult] = useState<any>(null);

  const pickImage = async () => {
    const response = await launchImageLibrary({
      mediaType: 'photo',
    });

    const uri = response.assets?.[0]?.uri;

    console.log('IMAGE URI => ', uri);

    if (!uri) {
      return;
    }

    try {
      const res = await SmartOCR.scanImage(uri);

      console.log('OCR RESULT => ', res);

      setResult(res);
    } catch (e) {
      console.log('OCR ERROR => ', e);
    }
  };

  return (
    <SafeAreaView style={{ flex: 1, padding: 20 }}>
      <Button title="Pick Image" onPress={pickImage} />

      <ScrollView>
        <Text style={{ marginTop: 20 }}>{JSON.stringify(result, null, 2)}</Text>
      </ScrollView>
    </SafeAreaView>
  );
}
