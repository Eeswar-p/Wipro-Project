import { useEffect } from 'react';

function withLogger(WrappedComponent, componentName) {
  function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger] Mounted: ${componentName}`, props);
      return () => {
        console.log(`[withLogger] Unmounted: ${componentName}`);
      };
    }, []);

    return <WrappedComponent {...props} />;
  }

  LoggedComponent.displayName = `withLogger(${componentName})`;
  return LoggedComponent;
}

export default withLogger;
