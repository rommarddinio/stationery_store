package org.example.Utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.example.DTO.Pair;
import org.example.DTO.Wrapper;
import org.example.Services.OrderService;
import org.example.Models.Entities.*;
import org.example.Models.TCP.Request;
import org.example.Models.TCP.Response;
import org.example.Enums.ResponseStatus;
import org.example.Models.TCP.ServiceResponse;
import org.example.Serializer.GsonConfig;
import org.example.Services.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.Map;


public class ClientThread implements Runnable {
    private static final Logger logger = LogManager.getLogger(ClientThread.class);
    private static final Logger connectionLogger = LogManager.getLogger("org.example.connection");
    private Socket clientSocket;
    private Request request;
    private Response response;
    private Gson gson;
    private BufferedReader in;
    private PrintWriter out;


    public ClientThread(Socket clientSocket) throws IOException {
        response = new Response();
        request = new Request();
        this.clientSocket = clientSocket;
        gson = GsonConfig.getGson();
        in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        out = new PrintWriter(clientSocket.getOutputStream());
    }

    private final ProductService productService = new ProductService();
    private final CharacteristicService characteristicService = new CharacteristicService();
    private final UserService userService = new UserService();
    private final CategoryService categoryService = new CategoryService();
    private final FabricService fabricService = new FabricService();
    private final StatusService statusService = new StatusService();
    private final CartService cartService = new CartService();
    private final OrderService orderService = new OrderService();
    private final ProductOrderService productOrderService = new ProductOrderService();
    private final PriceHistoryService priceHistoryService = new PriceHistoryService();
    private final RoleService roleService = new RoleService();
    private final SaleService saleService = new SaleService();


    @Override
    public void run() {
        try {
            logger.info("Клиент подключился: {}:{}", clientSocket.getInetAddress(), clientSocket.getPort());
            connectionLogger.info("Клиент подключился: {}:{}", clientSocket.getInetAddress(), clientSocket.getPort());
            while (clientSocket.isConnected()) {
                String message = in.readLine();
                logger.debug("Получен запрос: {}", message);

                request = gson.fromJson(message, Request.class);
                logger.info("Обработка запроса: {}", request.getRequestType());
                switch (request.getRequestType()) {
                    case REGISTER: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        user.setRole(roleService.setCustomer());
                        user.setStatus(statusService.findByValue("Активен"));
                        ServiceResponse<User> serviceResponse = userService.register(user);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    case LOGIN: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        ServiceResponse<User> serviceResponse = userService.login(user);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    case GET_ALL_PRODUCTS: {
                        List<Product> products = productService.findAllEntities();
                        Type productListType = new TypeToken<List<Product>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(products, productListType));
                        break;
                    }
                    case GET_ACTIVE_PRODUCTS: {
                        List<Product> products = productService.findActiveProducts();
                        Type productListType = new TypeToken<List<Product>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(products, productListType));
                        break;
                    }
                    case GET_PRODUCTS_MAIN: {
                        List<Product> products = productService.findTop4ByCategory();
                        Type productListType = new TypeToken<List<Product>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(products, productListType));
                        break;
                    }
                    case GET_CATEGORY_PRODUCT: {
                        Category category = gson.fromJson(request.getRequestMessage(), Category.class);
                        List<Product> products = productService.find10ByCategory(category);
                        Type productListType = new TypeToken<List<Product>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(products, productListType));
                        break;
                    }
                    case GET_PRODUCT: {
                        Integer id = gson.fromJson(request.getRequestMessage(), Integer.class);
                        ServiceResponse<Product> productServiceResponse = productService.findById(id);
                        Wrapper<Product, Characteristic> wrapper = new Wrapper<>(productServiceResponse.getData(),
                                characteristicService.findByProductEntities(productServiceResponse.getData()));
                        response = new Response(productServiceResponse.getStatus(), productServiceResponse.getMessage(),
                                gson.toJson(wrapper));
                        break;
                    }
                    case UPDATE_PRODUCT: {
                        Type type = new TypeToken<Wrapper<Product, Characteristic>>(){}.getType();
                        Wrapper<Product, Characteristic> product = gson.fromJson(request.getRequestMessage(), type);
                        ServiceResponse<Wrapper<Product, Characteristic>> serviceResponse = productService.updateProduct(product);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData(), Wrapper.class));
                        break;
                    }
                    case ADD_PRODUCT: {
                        Type type = new TypeToken<Wrapper<Product, Characteristic>>(){}.getType();
                        Wrapper<Product, Characteristic> product = gson.fromJson(request.getRequestMessage(), type);
                        ServiceResponse<Wrapper<Product, Characteristic>> serviceResponse = productService.saveProduct(product);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData(), Wrapper.class));
                        break;
                    }
                    case GET_CATEGORIES: {
                        List<Category> categories = categoryService.findAllEntities();
                        Type productListType = new TypeToken<List<Category>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(categories, productListType));
                        break;
                    }
                    case GET_FABRICS: {
                        List<Fabric> fabrics = fabricService.findAllEntities();
                        Type productListType = new TypeToken<List<Fabric>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(fabrics, productListType));
                        break;
                    }
                    case FILTER_PRODUCTS: {
                        Type type = new TypeToken<Map<String, Object>>(){}.getType();
                        Map<String, Object> filters = gson.fromJson(request.getRequestMessage(), type);
                        List<Product> products = productService.filterProducts(filters);
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(products));
                        break;
                    }
                    case DELETE_PRODUCT: {
                        Product product = gson.fromJson(request.getRequestMessage(), Product.class);
                        productService.deleteEntity(product);
                        response = new Response(ResponseStatus.OK, "Товар удалён.", null);
                        break;
                    }
                    case RESTORE_PRODUCT: {
                        Product product = gson.fromJson(request.getRequestMessage(), Product.class);
                        ServiceResponse<Product> serviceResponse = productService.restoreEntity(product);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                null);
                        break;
                    }
                    case GET_CUSTOMERS: {
                        List<User> users = userService.findCustomers();
                        Type productListType = new TypeToken<List<User>>(){}.getType();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(users, productListType));
                        break;
                    }
                    case GET_STATUSES: {
                        List<Status> statuses = statusService.findAllEntities();
                        Type statusList = new TypeToken <List<Status>>(){}.getType();
                        response = new Response (ResponseStatus.OK, null,
                                gson.toJson(statuses, statusList));
                        break;
                    }
                    case UPDATE_USER: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        ServiceResponse<User> serviceResponse = userService.updateUser(user);
                        response = new Response (serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    case UPDATE_CART: {
                        Cart cart = gson.fromJson(request.getRequestMessage(), Cart.class);
                        ServiceResponse<Cart> serviceResponse = cartService.addToCart(cart);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                null);
                        break;
                    }
                    case UPDATE_ALL_CART: {
                        Type dataType = new TypeToken<List<Cart>>(){}.getType();
                        List<Cart> carts = gson.fromJson(request.getRequestMessage(), dataType);
                        cartService.updateEntities(carts);
                        response = new Response(ResponseStatus.OK, null, null);
                        break;
                    }
                    case GET_USER_CART: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        List<Cart> cartList = cartService.getProductsByUser(user);
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(cartList));
                        break;
                    }
                    case DELETE_PRODUCT_FROM_CART:{
                        Cart cart = gson.fromJson(request.getRequestMessage(), Cart.class);
                        cartService.deleteEntity(cart);
                        response = new Response(ResponseStatus.OK, null, null);
                        break;
                    }
                    case CREATE_ORDER: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        ServiceResponse<Order> serviceResponse = orderService.setOrder(user);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(), null);
                        break;
                    }
                    case CLEAR_CART: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        cartService.deleteEntityByUser(user);
                        response = new Response(ResponseStatus.OK, null, null);
                        break;
                    }
                    case GET_ORDERS: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        ServiceResponse<List<Wrapper<Order, ProductOrder>>> serviceResponse = orderService.getGroupedOrders(user);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    case GET_PRICE_HISTORY: {
                        Product product = gson.fromJson(request.getRequestMessage(), Product.class);
                        List<PriceHistory> priceHistoryList = priceHistoryService.findNotesByProduct(product);
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(priceHistoryList));
                        break;
                    }
                    case ADD_CARD_DETAILS: {
                        User user = gson.fromJson(request.getRequestMessage(), User.class);
                        ServiceResponse<User> serviceResponse = userService.addCardDetails(user);
                        response = new Response (serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    case GET_ALL_ORDERS: {
                        List<Order> orders = orderService.findAll();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(orders));
                        break;
                    }
                    case GET_TOP_PRODUCTS: {
                        List<Pair<Product, Integer>> top10 = productOrderService.getTop10();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(top10));
                        break;
                    }
                    case GET_ALL_PRODUCT_ORDERS: {
                        List<ProductOrder> productOrderList = productOrderService.findAllEntities();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(productOrderList));
                        break;
                    }
                    case GET_SALES: {
                        List<Sale> sales = saleService.findAllEntities();
                        response = new Response(ResponseStatus.OK, null,
                                gson.toJson(sales));
                        break;
                    }
                    case UPDATE_PASSWORD: {
                        Type dataType = new TypeToken<Pair<User, String>>(){}.getType();
                        Pair<User, String> newUser = gson.fromJson(request.getRequestMessage(), dataType);
                        ServiceResponse<User> serviceResponse = userService.setNewPassword(newUser);
                        response = new Response(serviceResponse.getStatus(), serviceResponse.getMessage(),
                                gson.toJson(serviceResponse.getData()));
                        break;
                    }
                    default:
                        response = new Response(ResponseStatus.ERROR, "Функция не реализована! Попробуйте позже", null);
                        break;
                }
                out.println(gson.toJson(response));
                out.flush();
                logger.info("Отправлен ответ с статусом: {}", response.getResponseStatus());
            }
        } catch (SocketException e) {
            logger.warn("Сокет отключён: {}:{}", clientSocket.getInetAddress(), clientSocket.getPort());
        } catch (Exception e) {
            logger.error("Ошибка в ClientThread: ", e);
        } finally {
            logger.info("Клиент {}:{} закрыл соединение.", clientSocket.getInetAddress(), clientSocket.getPort());
            connectionLogger.info("Клиент {}:{} закрыл соединение.", clientSocket.getInetAddress(), clientSocket.getPort());
            try {
                clientSocket.close();
                in.close();
                out.close();
            } catch (IOException e) {
                logger.error("Ошибка при закрытии соединения: ", e);
            }
        }
    }
}
