using UnityEngine;

/// <summary>
/// Attach to a GameObject named "Bridge". React Native posts to this via
/// unityRef.postMessage('Bridge', 'ReceiveFromReactNative', payload).
/// </summary>
public class ReceiveFromReactNative : MonoBehaviour
{
    public void ReceiveFromReactNative(string message)
    {
        Debug.Log("RN → Unity: " + message);

        if (Application.platform == RuntimePlatform.Android)
        {
            using (AndroidJavaClass jc =
                       new AndroidJavaClass("com.azesmwayreactnativeunity.ReactNativeUnityViewManager"))
            {
                jc.CallStatic("sendMessageToMobileApp", "unity-received:" + message);
            }
        }
    }
}
