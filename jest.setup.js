jest.mock('@azesmway/react-native-unity', () => {
  const React = require('react');
  const {View} = require('react-native');

  class MockUnityView extends React.Component {
    postMessage() {}
    unloadUnity() {}
    pauseUnity() {}
    resumeUnity() {}
    windowFocusChanged() {}

    render() {
      return React.createElement(View, this.props);
    }
  }

  return {
    __esModule: true,
    default: MockUnityView,
  };
});
