package by.bseu.pp.lab09;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;

@Service
@Transactional
public class ProductService {
 private final ProductRepository repository;

 public ProductService(ProductRepository repository) {
  this.repository = repository;
 }

 @Transactional(readOnly = true)
 public List<ProductResponse> list() {
  return repository.findAll().stream().map(ProductResponse::from).toList();
 }

 @Transactional(readOnly = true)
 public ProductResponse get(long id) {
  return ProductResponse.from(repository.findById(id).orElseThrow(() -> new NotFoundException(id)));
 }

 public ProductResponse create(ProductRequest request) {
  try {
   Product created = repository.insert(request);
   return ProductResponse.from(created);
  } catch (DuplicateKeyException ex) {
   throw new ConflictException("Товар с SKU " + request.sku() + " уже существует");
  }
 }

 public ProductResponse update(long id, ProductRequest request) {
  try {
   if (!repository.update(id, request)) {
    throw new NotFoundException(id);
   }
   return get(id);
  } catch (DuplicateKeyException ex) {
   throw new ConflictException("Товар с SKU " + request.sku() + " уже существует");
  }
 }

 public ProductResponse changeStock(long id, StockRequest request) {
  get(id);
  int delta = request.delta();
  if (delta == 0) {
   throw new ConflictException("Изменение остатка (delta) не может быть равно 0");
  }
  if (!repository.changeStock(id, delta)) {
   throw new ConflictException("Недопустимый итоговый остаток товара (должен быть от 0 до 1000000)");
  }
  return get(id);
 }

 public void delete(long id) {
  if (!repository.delete(id)) {
   throw new NotFoundException(id);
  }
 }
}
