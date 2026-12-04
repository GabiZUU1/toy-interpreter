package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static interpreter.controller.GarbageCollector.*;
import static java.lang.IO.println;

public class Controller
{
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag)
    {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public List<PrgState> removeCompletedPrg(List<PrgState> inPrgList)
    {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    public void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException
    {
        for(PrgState p : prgList)
        {
            this.display(p);
            this.repo.logPrgStateExec(p);
        }

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map(p -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for(Future<Optional<PrgState>> future : this.executor.invokeAll(callList))
        {
            try
            {
                future.get().ifPresent(newPrgList::add);
            }
            catch (ExecutionException e)
            {
                if(e.getCause() instanceof MyException me) throw me;
                throw new MyException("unexpected error: " + e.getCause());
            }
        }

        prgList.addAll(newPrgList);

        for(PrgState p : prgList)
        {
            this.repo.logPrgStateExec(p);
        }
        this.repo.setPrgList(prgList);
    }

    public void allStep() throws MyException, InterruptedException
    {
        this.executor = Executors.newFixedThreadPool(2);
        try
        {
            List<PrgState> prgList = this.removeCompletedPrg(this.repo.getPrgList());
            while(!prgList.isEmpty())
            {
                this.collectGarbage(prgList);
                this.oneStepForAllPrg(prgList);
                prgList = this.removeCompletedPrg(this.repo.getPrgList());
            }
        }
        finally
        {
            this.executor.shutdownNow();
        }
    }

    public void collectGarbage(List<PrgState> prgList)
    {
        Set<Integer> roots = getAddrFromSymTable(prgList.stream()
                .flatMap(p -> p.getSymTable().toMap().values().stream())
                .toList());
        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(safeGarbageCollector(roots, heap.getContent()));
    }

    private void display(PrgState state)
    {
        if(this.displayFlag)
        {
            println();
            //println("*".repeat(state.toString().length()));
            println(state);
        }
    }
}
