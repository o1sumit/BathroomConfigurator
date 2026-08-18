/**
 * Android try-out for @azesmway/react-native-unity.
 *
 * @format
 */

import UnityView from '@azesmway/react-native-unity';
import {useCallback, useEffect, useRef, useState} from 'react';
import {
  Pressable,
  StatusBar,
  StyleSheet,
  Text,
  View,
  useColorScheme,
} from 'react-native';
import {SafeAreaProvider, useSafeAreaInsets} from 'react-native-safe-area-context';

const UNITY_GAME_OBJECT = 'Bridge';
const UNITY_METHOD = 'ReceiveFromReactNative';

function App() {
  const isDarkMode = useColorScheme() === 'dark';

  return (
    <SafeAreaProvider>
      <StatusBar barStyle={isDarkMode ? 'light-content' : 'dark-content'} />
      <UnityTryOut />
    </SafeAreaProvider>
  );
}

function UnityTryOut() {
  const insets = useSafeAreaInsets();
  const unityRef = useRef<UnityView>(null);
  const [lastFromUnity, setLastFromUnity] = useState('none yet');
  const [lastFromRn, setLastFromRn] = useState('none yet');

  const pingUnity = useCallback(() => {
    const payload = `hello-from-rn:${Date.now()}`;
    setLastFromRn(payload);
    unityRef.current?.postMessage(UNITY_GAME_OBJECT, UNITY_METHOD, payload);
  }, []);

  useEffect(() => {
    const timer = setTimeout(pingUnity, 1500);
    return () => clearTimeout(timer);
  }, [pingUnity]);

  return (
    <View style={styles.root}>
      <UnityView
        ref={unityRef}
        style={styles.unity}
        fullScreen={false}
        androidKeepPlayerMounted
        onUnityMessage={event => {
          setLastFromUnity(event.nativeEvent.message);
        }}
      />
      <View style={[styles.panel, {paddingBottom: Math.max(insets.bottom, 12)}]}>
        <Text style={styles.label}>RN → Unity</Text>
        <Text style={styles.value} numberOfLines={2}>
          {lastFromRn}
        </Text>
        <Text style={styles.label}>Unity → RN</Text>
        <Text style={styles.value} numberOfLines={2}>
          {lastFromUnity}
        </Text>
        <Pressable
          accessibilityRole="button"
          onPress={pingUnity}
          style={styles.button}>
          <Text style={styles.buttonLabel}>Ping Unity</Text>
        </Pressable>
      </View>
    </View>
  );
}

const CONTROL_HEIGHT = 40;

const styles = StyleSheet.create({
  root: {
    flex: 1,
    backgroundColor: '#101418',
  },
  unity: {
    flex: 1,
  },
  panel: {
    backgroundColor: '#182026',
    paddingHorizontal: 16,
    paddingTop: 12,
    gap: 6,
  },
  label: {
    color: '#8AA0AD',
    fontSize: 12,
    fontWeight: '600',
  },
  value: {
    color: '#F4F7F8',
    fontSize: 14,
  },
  button: {
    height: CONTROL_HEIGHT,
    marginTop: 8,
    borderRadius: 8,
    backgroundColor: '#3D8BFF',
    alignItems: 'center',
    justifyContent: 'center',
    alignSelf: 'stretch',
  },
  buttonLabel: {
    color: '#FFFFFF',
    fontSize: 15,
    fontWeight: '600',
  },
});

export default App;
