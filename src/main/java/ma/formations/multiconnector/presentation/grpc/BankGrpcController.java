package ma.formations.multiconnector.presentation.grpc;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountRequest;
import ma.formations.multiconnector.dtos.bankaccount.AddBankAccountResponse;
import ma.formations.multiconnector.dtos.bankaccount.BankAccountDto;
import ma.formations.multiconnector.dtos.customer.*;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferRequest;
import ma.formations.multiconnector.dtos.transaction.AddWirerTransferResponse;
import ma.formations.multiconnector.dtos.transaction.GetTransactionListRequest;
import ma.formations.multiconnector.dtos.transaction.TransactionDto;
import ma.formations.multiconnector.dtos.user.UserDto;
import ma.formations.multiconnector.enums.AccountStatus;
import ma.formations.multiconnector.grpc.stub.Bank;
import ma.formations.multiconnector.grpc.stub.BankServiceGrpc;
import ma.formations.multiconnector.service.IBankAccountService;
import ma.formations.multiconnector.service.ICustomerService;
import ma.formations.multiconnector.service.ITransactionService;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
@GrpcService
public class BankGrpcController extends BankServiceGrpc.BankServiceImplBase {
    private ICustomerService customerService;
    private IBankAccountService bankAccountService;
    private ITransactionService transactionService;

    @Override
    public void customers(Bank.CustomersRequest request, StreamObserver<Bank.CustomersResponse> responseObserver) {
        List<CustomerDto> customers = customerService.getAllCustomers();
        Bank.CustomersResponse response = Bank.CustomersResponse.newBuilder().
                addAllCustomers(
                        customers.stream().map(this::toProto).
                                collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void customerByIdentity(Bank.CustomerByIdentityRequest request, StreamObserver<Bank.CustomerByIdentityResponse> responseObserver) {
        CustomerDto customerDto = customerService.getCustomByIdentity(request.getIdentityRef());
        Bank.CustomerByIdentityResponse response = Bank.CustomerByIdentityResponse.newBuilder().
                setCustomer(toProto(customerDto)).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void createCustomer(Bank.CreateCustomerRequest request, StreamObserver<Bank.CreateCustomerResponse> responseObserver) {
        AddCustomerResponse addCustomerResponse = customerService.createCustomer(AddCustomerRequest.builder().
                username(request.getUsername()).
                identityRef(request.getIdentityRef()).
                firstname(request.getFirstname()).
                lastname(request.getLastname()).
                build());
        Bank.CreateCustomerResponse response = Bank.CreateCustomerResponse.newBuilder().
                setMessage(addCustomerResponse.getMessage()).
                setCustomer(toCustomerProto(addCustomerResponse.getId(), addCustomerResponse.getUsername(), addCustomerResponse.getIdentityRef(),
                        addCustomerResponse.getFirstname(), addCustomerResponse.getLastname())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void updateCustomer(Bank.UpdateCustomerRequest request, StreamObserver<Bank.UpdateCustomerResponse> responseObserver) {

        UpdateCustomerResponse updateCustomerResponse = customerService.updateCustomer(
                request.getIdentityRef(), UpdateCustomerRequest.builder().
                        username(request.getUpdatedCustomer().getUsername()).
                        firstname(request.getUpdatedCustomer().getFirstname()).
                        lastname(request.getUpdatedCustomer().getLastname()).
                        build());
        Bank.UpdateCustomerResponse response = Bank.UpdateCustomerResponse.newBuilder().
                setMessage(updateCustomerResponse.getMessage()).
                setCustomer(toCustomerProto(updateCustomerResponse.getId(), updateCustomerResponse.getUsername(), updateCustomerResponse.getIdentityRef(),
                        updateCustomerResponse.getFirstname(), updateCustomerResponse.getLastname())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void deleteCustomer(Bank.DeleteCustomerRequest request, StreamObserver<Bank.DeleteCustomerResponse> responseObserver) {
        String message = customerService.deleteCustomerByIdentityRef(request.getIdentityRef());
        Bank.DeleteCustomerResponse response = Bank.DeleteCustomerResponse.newBuilder().
                setMessage(message).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }


    @Override
    public void bankAccounts(Bank.BankAccountsRequest request, StreamObserver<Bank.BankAccountsResponse> responseObserver) {
        List<BankAccountDto> bankAccounts = bankAccountService.getAllBankAccounts();
        Bank.BankAccountsResponse response = Bank.BankAccountsResponse.newBuilder().
                addAllBankAccount(
                        bankAccounts.stream().
                                map(this::toProto).
                                collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void bankAccountByRib(Bank.BankAccountByRibRequest request, StreamObserver<Bank.BankAccountByRibResponse> responseObserver) {
        BankAccountDto bankAccount = bankAccountService.getBankAccountByRib(request.getRib());

        Bank.BankAccountByRibResponse response = Bank.BankAccountByRibResponse.newBuilder().
                setBankAccount(toProto(bankAccount)).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void addBankAccount(Bank.AddBankAccountRequest request, StreamObserver<Bank.AddBankAccountResponse> responseObserver) {
        AddBankAccountResponse addBankAccountResponse = bankAccountService.saveBankAccount(
                AddBankAccountRequest.builder().
                        rib(request.getRib()).
                        amount(request.getAmount()).
                        customerIdentityRef(request.getCustomerIdentityRef()).
                        build());
        Bank.AddBankAccountResponse response = Bank.AddBankAccountResponse.newBuilder().
                setMessage(addBankAccountResponse.getMessage()).
                setBankAccount(toAccountProto(addBankAccountResponse.getId(), addBankAccountResponse.getRib(),
                        addBankAccountResponse.getAmount(), addBankAccountResponse.getCreatedAt(),
                        addBankAccountResponse.getAccountStatus(), addBankAccountResponse.getCustomer())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void addWirerTransfer(Bank.AddWirerTransferRequest request, StreamObserver<Bank.AddWirerTransferResponse> responseObserver) {
        AddWirerTransferResponse addWirerTransferResponse = transactionService.wiredTransfer(AddWirerTransferRequest.builder().
                ribFrom(request.getRibFrom()).
                ribTo(request.getRibTo()).
                amount(request.getAmount()).
                username(request.getUsername()).
                build());
        Bank.AddWirerTransferResponse response = Bank.AddWirerTransferResponse.newBuilder().
                setMessage(addWirerTransferResponse.getMessage()).
                setTransactionFrom(toProto(addWirerTransferResponse.getTransactionFrom())).
                setTransactionTo(toProto(addWirerTransferResponse.getTransactionTo())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getTransactions(Bank.GetTransactionsRequest request, StreamObserver<Bank.GetTransactionsResponse> responseObserver) {
        List<TransactionDto> transactions = transactionService.getTransactions(GetTransactionListRequest.builder().
                rib(request.getRib()).
                dateFrom(request.getDateFrom()).
                dateTo(request.getDateTo()).
                build());
        Bank.GetTransactionsResponse response = Bank.GetTransactionsResponse.newBuilder().
                addAllTransaction(transactions.stream().
                        map(this::toProto).
                        collect(Collectors.toList())).
                build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();

    }

    // Conversions explicites : ModelMapper ne sait pas remplir les classes générées par protobuf.
    private Bank.CustomerDTO toProto(CustomerDto dto) {
        return toCustomerProto(dto.getId(), dto.getUsername(), dto.getIdentityRef(), dto.getFirstname(), dto.getLastname());
    }

    private Bank.CustomerDTO toCustomerProto(Long id, String username, String identityRef, String firstname, String lastname) {
        return Bank.CustomerDTO.newBuilder().
                setId(Objects.requireNonNullElse(id, 0L)).
                setUsername(text(username)).
                setIdentityRef(text(identityRef)).
                setFirstname(text(firstname)).
                setLastname(text(lastname)).
                build();
    }

    private Bank.BankAccountDto toProto(BankAccountDto dto) {
        return toAccountProto(dto.getId(), dto.getRib(), dto.getAmount(), dto.getCreatedAt(), dto.getAccountStatus(), dto.getCustomer());
    }

    private Bank.BankAccountDto toAccountProto(Long id, String rib, Double amount, String createdAt,
                                               AccountStatus accountStatus, CustomerDto customer) {
        Bank.BankAccountDto.Builder builder = Bank.BankAccountDto.newBuilder().
                setId(Objects.requireNonNullElse(id, 0L)).
                setRib(text(rib)).
                setAmount(Objects.requireNonNullElse(amount, 0d)).
                setCreatedAt(text(createdAt)).
                setAccountStatus(text(accountStatus));
        if (customer != null)
            builder.setCustomer(toProto(customer));
        return builder.build();
    }

    private Bank.TransactionDto toProto(TransactionDto dto) {
        Bank.TransactionDto.Builder builder = Bank.TransactionDto.newBuilder().
                setCreatedAt(text(dto.getCreatedAt())).
                setTransactionType(text(dto.getTransactionType())).
                setAmount(Objects.requireNonNullElse(dto.getAmount(), 0d));
        if (dto.getBankAccount() != null)
            builder.setBankAccount(toProto(dto.getBankAccount()));
        UserDto user = dto.getUser();
        if (user != null)
            builder.setUser(Bank.UserDto.newBuilder().
                    setUsername(text(user.getUsername())).
                    setFirstname(text(user.getFirstname())).
                    setLastname(text(user.getLastname())).
                    build());
        return builder.build();
    }

    private static String text(Object value) {
        return Objects.toString(value, "");
    }
}
