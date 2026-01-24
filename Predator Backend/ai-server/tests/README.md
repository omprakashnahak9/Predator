# 🧪 Tests Directory

This directory contains all test files for the AI server, including unit tests, integration tests, and performance tests.

## Structure

```
tests/
├── unit/
│   ├── test_model.py           # Model loading and inference tests
│   ├── test_api.py             # API endpoint tests
│   └── test_utils.py           # Utility function tests
├── integration/
│   ├── test_detection.py       # End-to-end detection tests
│   ├── test_training.py        # Training pipeline tests
│   └── test_deployment.py      # Deployment tests
├── performance/
│   ├── test_inference_speed.py # Inference speed benchmarks
│   ├── test_memory_usage.py    # Memory usage tests
│   └── test_load.py            # Load testing
├── fixtures/
│   ├── sample_images/          # Test images
│   ├── sample_videos/          # Test videos
│   └── mock_data.py            # Mock data generators
└── conftest.py                 # Pytest configuration
```

## Running Tests

### Run All Tests
```bash
pytest tests/
```

### Run Specific Test Category
```bash
# Unit tests only
pytest tests/unit/

# Integration tests
pytest tests/integration/

# Performance tests
pytest tests/performance/
```

### Run Specific Test File
```bash
pytest tests/unit/test_model.py
```

### Run with Coverage
```bash
pytest --cov=. --cov-report=html tests/
```

### Run with Verbose Output
```bash
pytest -v tests/
```

## Test Examples

### Unit Test Example

```python
# tests/unit/test_model.py
import pytest
from ultralytics import RTDETR

def test_model_loading():
    """Test that model loads successfully"""
    model = RTDETR('rtdetr-x.pt')
    assert model is not None
    assert hasattr(model, 'predict')

def test_model_inference():
    """Test model inference on sample image"""
    model = RTDETR('rtdetr-x.pt')
    results = model('tests/fixtures/sample_images/test.jpg')
    assert len(results) > 0
    assert hasattr(results[0], 'boxes')

@pytest.mark.parametrize("confidence", [0.3, 0.5, 0.7])
def test_confidence_threshold(confidence):
    """Test different confidence thresholds"""
    model = RTDETR('rtdetr-x.pt')
    results = model('tests/fixtures/sample_images/test.jpg', conf=confidence)
    assert len(results) > 0
```

### API Test Example

```python
# tests/unit/test_api.py
from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_health_endpoint():
    """Test health check endpoint"""
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "healthy"

def test_detect_endpoint():
    """Test detection endpoint"""
    with open("tests/fixtures/sample_images/test.jpg", "rb") as f:
        response = client.post(
            "/detect",
            files={"file": ("test.jpg", f, "image/jpeg")}
        )
    assert response.status_code == 200
    data = response.json()
    assert "detections" in data
    assert "threat_level" in data

def test_invalid_image():
    """Test with invalid image"""
    response = client.post(
        "/detect",
        files={"file": ("test.txt", b"not an image", "text/plain")}
    )
    assert response.status_code == 400
```

### Integration Test Example

```python
# tests/integration/test_detection.py
import pytest
from pathlib import Path

def test_end_to_end_detection():
    """Test complete detection pipeline"""
    # Load model
    from ultralytics import RTDETR
    model = RTDETR('models/shoplifting_model.pt')
    
    # Run detection
    test_images = Path('tests/fixtures/sample_images').glob('*.jpg')
    for img_path in test_images:
        results = model(str(img_path))
        assert len(results) > 0
        
        # Verify detection format
        for result in results:
            assert hasattr(result, 'boxes')
            assert hasattr(result, 'names')

def test_shoplifting_detection():
    """Test shoplifting-specific detection"""
    from main import analyze_frame
    
    # Test with shoplifting scenario
    with open('tests/fixtures/sample_images/shoplifting.jpg', 'rb') as f:
        result = analyze_frame(f)
    
    assert result['threat_detected'] == True
    assert result['threat_level'] in ['medium', 'high', 'critical']
    assert result['suspicious_items_count'] > 0
```

### Performance Test Example

```python
# tests/performance/test_inference_speed.py
import time
import pytest
from ultralytics import RTDETR

@pytest.fixture
def model():
    return RTDETR('rtdetr-x.pt')

def test_inference_speed(model):
    """Test inference speed"""
    image_path = 'tests/fixtures/sample_images/test.jpg'
    
    # Warm up
    model(image_path)
    
    # Measure inference time
    times = []
    for _ in range(100):
        start = time.time()
        model(image_path)
        times.append(time.time() - start)
    
    avg_time = sum(times) / len(times)
    print(f"Average inference time: {avg_time*1000:.2f}ms")
    
    # Assert inference is fast enough
    assert avg_time < 0.5  # Less than 500ms

def test_batch_inference(model):
    """Test batch inference performance"""
    images = ['tests/fixtures/sample_images/test.jpg'] * 10
    
    start = time.time()
    results = model(images)
    batch_time = time.time() - start
    
    print(f"Batch inference time: {batch_time:.2f}s")
    print(f"Per-image time: {batch_time/len(images)*1000:.2f}ms")
    
    assert len(results) == len(images)
```

## Test Fixtures

### Sample Images

Place test images in `tests/fixtures/sample_images/`:
- `test.jpg` - General test image
- `person.jpg` - Image with person
- `shoplifting.jpg` - Shoplifting scenario
- `empty.jpg` - Empty scene
- `crowded.jpg` - Crowded scene

### Mock Data

```python
# tests/fixtures/mock_data.py
import numpy as np
from PIL import Image

def create_test_image(width=640, height=640):
    """Create a test image"""
    img_array = np.random.randint(0, 255, (height, width, 3), dtype=np.uint8)
    return Image.fromarray(img_array)

def create_test_detection():
    """Create mock detection result"""
    return {
        "success": True,
        "detections": [
            {
                "class": "person",
                "confidence": 0.95,
                "bbox": {"x1": 100, "y1": 150, "x2": 300, "y2": 500}
            }
        ],
        "person_count": 1,
        "threat_level": "low"
    }
```

## Pytest Configuration

```python
# tests/conftest.py
import pytest
from pathlib import Path

@pytest.fixture(scope="session")
def test_data_dir():
    """Return path to test data directory"""
    return Path(__file__).parent / "fixtures"

@pytest.fixture(scope="session")
def sample_image(test_data_dir):
    """Return path to sample image"""
    return test_data_dir / "sample_images" / "test.jpg"

@pytest.fixture
def model():
    """Load model for testing"""
    from ultralytics import RTDETR
    return RTDETR('rtdetr-x.pt')

# Markers
def pytest_configure(config):
    config.addinivalue_line("markers", "slow: marks tests as slow")
    config.addinivalue_line("markers", "gpu: marks tests that require GPU")
```

## Test Coverage

### Generate Coverage Report
```bash
pytest --cov=. --cov-report=html tests/
open htmlcov/index.html
```

### Coverage Goals
- Overall coverage: > 80%
- Critical paths: > 95%
- API endpoints: 100%

## Continuous Integration

### GitHub Actions Example

```yaml
# .github/workflows/tests.yml
name: Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up Python
      uses: actions/setup-python@v2
      with:
        python-version: '3.11'
    
    - name: Install dependencies
      run: |
        pip install -r requirements.txt
        pip install pytest pytest-cov
    
    - name: Run tests
      run: pytest --cov=. tests/
    
    - name: Upload coverage
      uses: codecov/codecov-action@v2
```

## Best Practices

1. **Test Coverage**: Aim for >80% coverage
2. **Fast Tests**: Keep unit tests fast (<1s each)
3. **Isolation**: Tests should be independent
4. **Fixtures**: Use fixtures for common setup
5. **Mocking**: Mock external dependencies
6. **Assertions**: Use clear, specific assertions
7. **Documentation**: Document test purpose
8. **CI/CD**: Run tests automatically

## Common Test Patterns

### Testing Exceptions
```python
def test_invalid_input():
    with pytest.raises(ValueError):
        process_invalid_data()
```

### Testing Async Functions
```python
@pytest.mark.asyncio
async def test_async_function():
    result = await async_function()
    assert result is not None
```

### Parametrized Tests
```python
@pytest.mark.parametrize("input,expected", [
    (1, 2),
    (2, 4),
    (3, 6),
])
def test_multiply(input, expected):
    assert multiply(input, 2) == expected
```

## Notes

- Write tests before fixing bugs
- Keep tests simple and focused
- Use descriptive test names
- Test edge cases and errors
- Run tests before committing
- Maintain test fixtures
- Update tests with code changes
