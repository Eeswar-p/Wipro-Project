import { Component } from 'react';

class ClassLifecycleDemo extends Component {
  constructor(props) {
    super(props);
    this.state = { count: 0 };
  }

  componentDidMount() {
    console.log('[Class] componentDidMount: Component mounted');
  }

  componentDidUpdate(prevProps, prevState) {
    if (prevState.count !== this.state.count) {
      console.log(`[Class] componentDidUpdate: count ${prevState.count} -> ${this.state.count}`);
    }
  }

  componentWillUnmount() {
    console.log('[Class] componentWillUnmount: Cleaning up before unmount');
  }

  render() {
    return (
      <div style={{ padding: '0.75rem', backgroundColor: '#fef3c7', borderRadius: '8px', marginTop: '0.5rem' }}>
        <strong>Class Component Counter:</strong> {this.state.count}{' '}
        <button type="button" onClick={() => this.setState((s) => ({ count: s.count + 1 }))}>
          Increment
        </button>
        <p style={{ margin: '0.25rem 0 0', fontSize: '0.85rem' }}>Open browser console to view lifecycle logs.</p>
      </div>
    );
  }
}

export default ClassLifecycleDemo;
